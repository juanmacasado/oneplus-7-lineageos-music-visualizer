// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.juanmacasado.musicvisualizer.core.ModuleStatus.State;
import java.util.Map;
import org.junit.Test;

public final class ModuleStatusTest {
    @Test
    public void everyStateSurvivesTheTrip() {
        for (State state : State.values()) {
            ModuleStatus sent = new ModuleStatus(state, "p", "artwork visible", "", "/a/base.apk");
            assertEquals(sent, ModuleStatus.fromMap(sent.toMap()));
        }
    }

    @Test
    public void unknownStatesAndMissingFieldsAreSafe() {
        assertNull(ModuleStatus.fromMap(Map.of()));
        assertNull(ModuleStatus.fromMap(Map.of("state", "FROM_THE_FUTURE")));
        ModuleStatus status = ModuleStatus.fromMap(Map.of("state", "ACTIVE"));
        assertEquals("", status.problem());
        assertEquals("", status.modulePath());
    }

    @Test
    public void longOrMultilineTextIsTrimmed() {
        ModuleStatus status = new ModuleStatus(State.STOPPED, "a\nb", "x".repeat(900), null, "");
        assertEquals("a b", status.problem());
        assertEquals(300, status.render().length());
    }

    @Test
    public void errorsAreDescribedWithoutTheirMessage() {
        String text = ModuleStatus.describe(new IllegalStateException("My Song - My Artist"));
        assertFalse(text, text.contains("Song"));
        assertTrue(text, text.startsWith("IllegalStateException at ModuleStatusTest.java:"));
    }

    @Test
    public void reflectionErrorsNameTheMissingMember() {
        String text = ModuleStatus.describe(new NoSuchFieldException("scrim.mState"));
        assertTrue(text, text.startsWith("NoSuchFieldException: scrim.mState at "));
    }
}
