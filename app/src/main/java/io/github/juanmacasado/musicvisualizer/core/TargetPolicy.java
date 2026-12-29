// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

/** Selects the ROM and device, independently of OTA dates and incremental build IDs. */
public final class TargetPolicy {
    private TargetPolicy() {}

    /**
     * The ROMs for the OnePlus 7 report the fingerprint of the stock system, so only the flavor
     * identifies them.
     *
     * @param flavor {@link BuildFlavor#read()}
     */
    public static boolean isSupported(int sdk, String flavor) {
        if (flavor == null) return false;
        return sdk >= 35 && flavor.matches("lineage_guacamoleb-(user|userdebug|eng)")
                || sdk >= 37 && flavor.matches("infinity_guacamoleb-(user|userdebug|eng)");
    }
}
