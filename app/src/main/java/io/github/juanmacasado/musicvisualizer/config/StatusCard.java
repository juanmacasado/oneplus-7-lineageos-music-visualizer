// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.config;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import io.github.juanmacasado.musicvisualizer.R;
import io.github.juanmacasado.musicvisualizer.core.BuildFlavor;
import io.github.juanmacasado.musicvisualizer.core.Diagnostic;
import io.github.juanmacasado.musicvisualizer.core.ModuleStatus;
import io.github.juanmacasado.musicvisualizer.core.ModuleStatus.State;
import io.github.juanmacasado.musicvisualizer.core.Options;

/**
 * Asks the module in SystemUI how it is doing while the settings are open, and shows the answer.
 * The answer is never stored: a saved one could claim the module runs when it was not loaded at
 * all.
 */
final class StatusCard {
    private static final long TIMEOUT_MS = 2500, REFRESH_MS = 3000;
    private final Context context;
    private final SharedPreferences prefs;
    private final TextView title, detail;
    private final Button retry;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable ask = this::ask, giveUp = () -> show(null);
    private ModuleStatus latest;

    StatusCard(
            Context context,
            SharedPreferences prefs,
            TextView title,
            TextView detail,
            Button retry) {
        this.context = context;
        this.prefs = prefs;
        this.title = title;
        this.detail = detail;
        this.retry = retry;
        title.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        title.setText(R.string.status_checking);
        detail.setVisibility(View.GONE);
        retry.setVisibility(View.GONE);
        retry.setOnClickListener(view -> {
            // The time makes every request different, also after clearing the app's data.
            int request = (int) (System.currentTimeMillis() / 1000);
            prefs.edit().putInt(ConfigProvider.RESUME_REQUEST, request).apply();
            ask();
        });
    }

    void start() {
        ConfigProvider.listen(status ->
                main.post(() -> {
                    main.removeCallbacks(giveUp);
                    show(status);
                }));
        ask();
    }

    void stop() {
        ConfigProvider.listen(null);
        main.removeCallbacksAndMessages(null);
    }

    private void ask() {
        main.removeCallbacks(ask);
        main.removeCallbacks(giveUp);
        context.getContentResolver().notifyChange(ConfigProvider.STATUS_URI, null);
        main.postDelayed(giveUp, TIMEOUT_MS);
        main.postDelayed(ask, REFRESH_MS);
    }

    private void show(ModuleStatus status) {
        latest = status;
        int name, text;
        if (status == null) {
            name = R.string.status_not_loaded;
            text = R.string.status_not_loaded_detail;
        } else if (outdated(status)) {
            name = R.string.status_update;
            text = R.string.status_update_detail;
        } else {
            Options options = new Options(prefs.getAll());
            boolean off = !options.art && !options.pulse;
            name =
                    switch (status.state()) {
                        case WAITING -> R.string.status_waiting;
                        case ACTIVE -> R.string.status_active;
                        case INCOMPATIBLE -> R.string.status_incompatible;
                        case STOPPED -> R.string.status_stopped;
                        case PAUSED -> R.string.status_paused;
                        case RESUMING -> R.string.status_resuming;
                    };
            text =
                    switch (status.state()) {
                        case WAITING -> R.string.status_waiting_detail;
                        case ACTIVE ->
                                off
                                        ? R.string.status_active_off_detail
                                        : R.string.status_active_detail;
                        case INCOMPATIBLE -> R.string.status_incompatible_detail;
                        case STOPPED -> R.string.status_stopped_detail;
                        case PAUSED -> R.string.status_paused_detail;
                        case RESUMING -> R.string.status_resuming_detail;
                    };
        }
        // Unchanged text is not set again, so screen readers do not repeat it.
        String newTitle = context.getString(name), newDetail = context.getString(text);
        if (!newTitle.contentEquals(title.getText())) title.setText(newTitle);
        if (!newDetail.contentEquals(detail.getText())) detail.setText(newDetail);
        detail.setVisibility(View.VISIBLE);
        boolean paused = status != null && status.state() == State.PAUSED;
        retry.setVisibility(paused ? View.VISIBLE : View.GONE);
    }

    private boolean outdated(ModuleStatus status) {
        String loaded = status.modulePath();
        return !loaded.isEmpty() && !loaded.equals(context.getPackageCodePath());
    }

    void copyDiagnostic(String version) {
        String report =
                Diagnostic.report(
                        version,
                        "Android "
                                + Build.VERSION.RELEASE
                                + " (SDK "
                                + Build.VERSION.SDK_INT
                                + "), "
                                + Build.FINGERPRINT
                                + " ("
                                + BuildFlavor.read()
                                + ")",
                        Build.TIME,
                        latest,
                        latest != null && outdated(latest),
                        new Options(prefs.getAll()));
        context.getSystemService(ClipboardManager.class)
                .setPrimaryClip(ClipData.newPlainText("LineageOS Music Visualizer", report));
    }
}
