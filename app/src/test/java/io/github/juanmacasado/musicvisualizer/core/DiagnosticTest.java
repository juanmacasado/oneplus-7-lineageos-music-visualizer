// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import org.junit.Test;

public final class DiagnosticTest {
    private static String report(ModuleStatus status, boolean outdated, Map<String, ?> settings) {
        return Diagnostic.report(
                "1.0", "ROM", 1765200000000L, status, outdated, new Options(settings));
    }

    @Test
    public void containsWhatABugReportNeeds() {
        ModuleStatus status =
                new ModuleStatus(
                        ModuleStatus.State.STOPPED,
                        "IllegalStateException at A.java:1",
                        "artwork visible",
                        "receiving audio",
                        "/data/app/x/base.apk");
        assertEquals(
                """
                LineageOS Music Visualizer 1.0
                ROM: ROM
                ROM build date: 2025-12-08
                Status: STOPPED
                Problem: IllegalStateException at A.java:1
                Lock screen: artwork visible
                Audio capture: receiving audio
                Artwork: on, blur 100, dim 45
                Pulse: off, SOLID, color ALBUM, 32 bars, 280 dp, 15 fps, vibration OFF\
                """,
                report(status, false, Map.of("art", true)));
    }

    @Test
    public void saysWhenTheModuleDidNotAnswerOrIsOutdated() {
        assertTrue(report(null, false, Map.of()).contains("Status: no answer from SystemUI"));
        ModuleStatus old = new ModuleStatus(ModuleStatus.State.ACTIVE, "", "", "", "/old.apk");
        String text = report(old, true, Map.of("players", "a.b,c.d"));
        assertTrue(text, text.contains("Status: ACTIVE (previous version)"));
        assertTrue(text, text.contains("Players: 2 chosen"));
        assertFalse("empty lines are left out", text.contains("Problem:"));
        assertFalse("no app names", text.contains("a.b"));
        assertFalse("no install paths", text.contains(".apk"));
    }
}
