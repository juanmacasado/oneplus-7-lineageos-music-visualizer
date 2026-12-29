// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.log;

import android.util.Log;

/**
 * The module's only path to logcat. Filter with {@code adb logcat -s LineageOSMusicVisualizer}.
 *
 * <p>Messages must not contain media titles, account names or other personal data.
 */
public final class ModuleLog {
    private static final String TAG = "LineageOSMusicVisualizer";

    private ModuleLog() {}

    public static void i(String message) {
        Log.i(TAG, message);
    }

    public static void w(String message) {
        Log.w(TAG, message);
    }

    public static void e(String message, Throwable error) {
        Log.e(TAG, message, error);
    }
}
