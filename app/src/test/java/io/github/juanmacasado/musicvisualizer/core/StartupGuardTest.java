// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public final class StartupGuardTest {
    @Rule public final TemporaryFolder folder = new TemporaryFolder();
    private File file;

    @Before
    public void setUp() {
        file = new File(folder.getRoot(), "files/startup");
    }

    /** A new SystemUI process. */
    private StartupGuard process(String identity) {
        return new StartupGuard(file, identity);
    }

    private void crashLoop() {
        for (int i = 0; i < StartupGuard.MAX_SHORT_STARTS; i++) assertTrue(process("a").begin());
    }

    @Test
    public void shortRunsInARowPauseTheModule() {
        crashLoop();
        assertFalse(process("a").begin());
        assertFalse("stays paused", process("a").begin());
    }

    @Test
    public void aStableRunResetsTheCount() {
        for (int i = 0; i < 10; i++) {
            StartupGuard guard = process("a");
            assertTrue("start " + i, guard.begin());
            if (i % 2 == 1) guard.markStable();
        }
    }

    @Test
    public void aPausedRunDoesNotCountAsStable() {
        crashLoop();
        StartupGuard paused = process("a");
        assertFalse(paused.begin());
        paused.markStable();
        assertFalse(process("a").begin());
    }

    @Test
    public void tryingAgainWorksOncePerRequest() {
        crashLoop();
        StartupGuard paused = process("a");
        assertFalse(paused.begin());
        assertFalse("never asked", paused.resume(0));
        assertTrue(paused.resume(7));
        assertFalse("same request", paused.resume(7));
        crashLoop();
        StartupGuard again = process("a");
        assertFalse("still crashing", again.begin());
        assertFalse("the old request does not resume it", again.resume(7));
        assertTrue(again.resume(8));
        assertTrue(process("a").begin());
    }

    @Test
    public void runningModulesIgnoreRequests() {
        StartupGuard guard = process("a");
        assertTrue(guard.begin());
        assertFalse(guard.resume(3));
    }

    @Test
    public void anUpdateOfTheModuleOrRomStartsOver() {
        crashLoop();
        assertFalse(process("a").begin());
        assertTrue(process("b").begin());
    }

    @Test
    public void brokenOrMissingFilesNeverStopTheModule() throws IOException {
        Files.createDirectories(file.getParentFile().toPath());
        Files.write(file.toPath(), new byte[] {'s', 't', 'a', 'r', 't', 's', '=', 'x', '\\', 'u'});
        assertTrue(process("a").begin());
        StartupGuard none = new StartupGuard(null, "a");
        for (int i = 0; i < 10; i++) assertTrue(none.begin());
        none.markStable();
        File unwritable = new File(folder.newFile("plain"), "below/a/file");
        for (int i = 0; i < 10; i++) assertTrue(new StartupGuard(unwritable, "a").begin());
    }
}
