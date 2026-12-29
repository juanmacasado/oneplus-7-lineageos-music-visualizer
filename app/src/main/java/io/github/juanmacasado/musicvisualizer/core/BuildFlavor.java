// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import android.annotation.SuppressLint;

/**
 * The product and variant the ROM was built as, such as {@code infinity_guacamoleb-user}. Some ROMs
 * report the fingerprint of the stock system, and this is what still identifies them.
 */
public final class BuildFlavor {
    private BuildFlavor() {}

    /** Empty when it cannot be read, which no supported ROM matches. */
    @SuppressLint("PrivateApi")
    public static String read() {
        try {
            Object value =
                    Class.forName("android.os.SystemProperties")
                            .getMethod("get", String.class)
                            .invoke(null, "ro.build.flavor");
            return value instanceof String flavor ? flavor : "";
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return "";
        }
    }
}
