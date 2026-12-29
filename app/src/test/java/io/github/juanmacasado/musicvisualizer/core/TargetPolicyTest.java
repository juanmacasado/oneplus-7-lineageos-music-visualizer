// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class TargetPolicyTest {
    @Test
    public void acceptsLineage() {
        assertTrue(TargetPolicy.isSupported(35, "lineage_guacamoleb-userdebug"));
        assertTrue(TargetPolicy.isSupported(37, "lineage_guacamoleb-user"));
        assertTrue(TargetPolicy.isSupported(38, "lineage_guacamoleb-eng"));
    }

    @Test
    public void acceptsInfinity() {
        assertTrue(TargetPolicy.isSupported(37, "infinity_guacamoleb-user"));
        assertTrue(TargetPolicy.isSupported(38, "infinity_guacamoleb-userdebug"));
    }

    @Test
    public void rejectsOlderAndroid() {
        assertFalse(TargetPolicy.isSupported(34, "lineage_guacamoleb-userdebug"));
        assertFalse(TargetPolicy.isSupported(36, "infinity_guacamoleb-user"));
    }

    @Test
    public void rejectsOtherDevicesAndRoms() {
        assertFalse(TargetPolicy.isSupported(37, "lineage_guacamole-userdebug"));
        assertFalse(TargetPolicy.isSupported(37, "infinity_guacamole-user"));
        assertFalse(TargetPolicy.isSupported(37, "xlineage_guacamoleb-user"));
        assertFalse(TargetPolicy.isSupported(37, "lineage_guacamoleb_custom-user"));
        assertFalse(TargetPolicy.isSupported(37, "OnePlus7-user"));
        assertFalse(TargetPolicy.isSupported(37, ""));
        assertFalse(TargetPolicy.isSupported(37, null));
    }
}
