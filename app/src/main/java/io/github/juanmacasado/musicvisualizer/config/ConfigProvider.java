// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.config;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.Process;
import io.github.juanmacasado.musicvisualizer.core.Constants;
import io.github.juanmacasado.musicvisualizer.core.ModuleStatus;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Only the module and SystemUI UID may read. The settings cannot be changed from outside; the only
 * thing SystemUI may send is the module's status, which is kept in memory.
 */
public final class ConfigProvider extends ContentProvider {
    public static final String AUTHORITY = "io.github.juanmacasado.musicvisualizer.oneplus7.config";
    public static final Uri URI = Uri.parse("content://" + AUTHORITY + "/config");
    public static final String PREFS = "settings";

    /** The settings app notifies this URI to ask the module in SystemUI for its status. */
    public static final Uri STATUS_URI = Uri.parse("content://" + AUTHORITY + "/status");

    /** Returns all settings as a Bundle. */
    public static final String METHOD_SNAPSHOT = "snapshot";

    /** SystemUI answers a status request with a {@link ModuleStatus} in the extras. */
    public static final String METHOD_REPORT = "report";

    /** Changes each time the user asks a paused module to try again. */
    public static final String RESUME_REQUEST = "resumeRequest";

    private static volatile Consumer<ModuleStatus> statusListener;

    /** Receives status reports on a binder thread; null stops them. */
    static void listen(Consumer<ModuleStatus> listener) {
        statusListener = listener;
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    private void enforceReader() {
        int uid = Binder.getCallingUid();
        if (uid == Process.myUid()) return;
        try {
            int sysui =
                    getContext().getPackageManager().getPackageUid(Constants.SYSTEMUI_PACKAGE, 0);
            if (uid == sysui) return;
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        throw new SecurityException("SystemUI UID required");
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        enforceReader();
        if (METHOD_REPORT.equals(method) && arg == null && extras != null) {
            Map<String, String> report = new HashMap<>();
            for (String key : extras.keySet()) report.put(key, extras.getString(key));
            ModuleStatus status = ModuleStatus.fromMap(report);
            Consumer<ModuleStatus> listener = statusListener;
            if (status != null && listener != null) listener.accept(status);
            return null;
        }
        if (!METHOD_SNAPSHOT.equals(method) || arg != null)
            throw new IllegalArgumentException("read-only snapshot");
        Bundle result = new Bundle();
        for (Map.Entry<String, ?> e :
                getContext().getSharedPreferences(PREFS, 0).getAll().entrySet()) {
            Object v = e.getValue();
            if (v instanceof Boolean) result.putBoolean(e.getKey(), (Boolean) v);
            if (v instanceof Integer) result.putInt(e.getKey(), (Integer) v);
            if (v instanceof String) result.putString(e.getKey(), (String) v);
        }
        return result;
    }

    @Override
    public Cursor query(Uri u, String[] p, String s, String[] a, String sort) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getType(Uri u) {
        enforceReader();
        return "vnd.android.cursor.item/vnd.musicvisualizer.config";
    }

    @Override
    public Uri insert(Uri u, ContentValues v) {
        throw new SecurityException("read-only");
    }

    @Override
    public int update(Uri u, ContentValues v, String s, String[] a) {
        throw new SecurityException("read-only");
    }

    @Override
    public int delete(Uri u, String s, String[] a) {
        throw new SecurityException("read-only");
    }
}
