// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.config;

import android.annotation.SuppressLint;
import android.content.Context;
import android.database.ContentObserver;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import io.github.juanmacasado.musicvisualizer.core.Constants;
import io.github.juanmacasado.musicvisualizer.core.ModuleStatus;
import io.github.juanmacasado.musicvisualizer.core.ModuleStatus.State;
import io.github.juanmacasado.musicvisualizer.core.StartupGuard;
import io.github.juanmacasado.musicvisualizer.log.ModuleLog;
import java.util.Map;

/**
 * Runs inside SystemUI and answers the settings app when it asks how the module is doing. It has
 * its own thread and does not depend on the hooks, so it still answers when they failed or were
 * never installed. No answer means the module is not loaded.
 */
public final class StatusReporter {
    private static final long RETRY_MS = 2000;
    private final String modulePath;
    private final StartupGuard guard;
    private final HandlerThread thread = new HandlerThread(Constants.threadName("status"));
    private Handler handler;
    private Context context; // status thread only
    private volatile State state = State.WAITING;
    private volatile String problem = "", render = "", pulse = "";

    public StatusReporter(String modulePath, StartupGuard guard) {
        this.modulePath = modulePath;
        this.guard = guard;
    }

    public void start(State initial) {
        state = initial;
        thread.start();
        handler = new Handler(thread.getLooper());
        handler.post(this::connect);
        handler.postDelayed(guard::markStable, StartupGuard.STABLE_MS);
    }

    /** The lock screen is attached and the user's settings are applied. */
    public void active() {
        if (state == State.WAITING) state = State.ACTIVE;
    }

    /** The module turned itself off. The first problem wins. */
    public void stopped(State why, Throwable error) {
        if (state != State.WAITING && state != State.ACTIVE) return;
        problem = ModuleStatus.describe(error);
        state = why;
    }

    public void render(String reason) {
        render = reason;
    }

    public void pulse(String reason) {
        pulse = reason;
    }

    /** The module loads before SystemUI has a context, so this waits for one. */
    @SuppressLint("PrivateApi") // Runs inside SystemUI; without it, the app shows "Not loaded".
    private void connect() {
        try {
            if (context == null)
                context =
                        (Context)
                                Class.forName("android.app.ActivityThread")
                                        .getMethod("currentApplication")
                                        .invoke(null);
            if (context != null) {
                context.getContentResolver()
                        .registerContentObserver(
                                ConfigProvider.STATUS_URI,
                                false,
                                new ContentObserver(handler) {
                                    @Override
                                    public void onChange(boolean self) {
                                        answer();
                                    }
                                });
                return;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            // SystemUI is still starting; try again below.
        }
        handler.postDelayed(this::connect, RETRY_MS);
    }

    private void answer() {
        try {
            if (state == State.PAUSED && guard.resume(resumeRequest())) {
                ModuleLog.i("The next SystemUI start will run the module again");
                state = State.RESUMING;
            }
            Bundle report = new Bundle();
            ModuleStatus status = new ModuleStatus(state, problem, render, pulse, modulePath);
            for (Map.Entry<String, String> e : status.toMap().entrySet())
                report.putString(e.getKey(), e.getValue());
            context.getContentResolver()
                    .call(ConfigProvider.URI, ConfigProvider.METHOD_REPORT, null, report);
        } catch (RuntimeException e) {
            ModuleLog.w("Status not delivered");
        }
    }

    private int resumeRequest() {
        Bundle settings =
                context.getContentResolver()
                        .call(ConfigProvider.URI, ConfigProvider.METHOD_SNAPSHOT, null, null);
        return settings == null ? 0 : settings.getInt(ConfigProvider.RESUME_REQUEST);
    }
}
