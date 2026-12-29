// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/**
 * Keeps the module out of a SystemUI restart loop. Each start is counted before any hook exists,
 * and the count goes back to zero once SystemUI has run for {@link #STABLE_MS}. After {@link
 * #MAX_SHORT_STARTS} short runs in a row the module stays paused until the user asks to try again,
 * or the module or the ROM changes.
 *
 * <p>It counts starts instead of comparing times, because the clock can jump during boot. A file
 * that cannot be read or written never stops the module.
 */
public final class StartupGuard {
    public static final int MAX_SHORT_STARTS = 3;
    public static final long STABLE_MS = 60_000;

    private static final String IDENTITY = "identity", STARTS = "starts", RESUMED = "resumed";
    private final File file;
    private final String identity;
    private int starts, resumed;
    private boolean paused;

    /**
     * @param file where the count is kept, or null to run without protection
     * @param identity changes whenever the module or the ROM changes, which starts a new count
     */
    public StartupGuard(File file, String identity) {
        this.file = file;
        this.identity = identity;
    }

    /** Counts this start; returns false when the module must stay paused. */
    public synchronized boolean begin() {
        Properties saved = load();
        resumed = number(saved, RESUMED);
        starts = identity.equals(saved.getProperty(IDENTITY)) ? number(saved, STARTS) : 0;
        paused = starts >= MAX_SHORT_STARTS;
        if (!paused) {
            starts++;
            save();
        }
        return !paused;
    }

    /** SystemUI has run long enough: this start was fine. */
    public synchronized void markStable() {
        if (paused) return;
        starts = 0;
        save();
    }

    /**
     * Lets the next start run again.
     *
     * @param request a number that changes each time the user asks to try again; 0 means never
     * @return whether this was a new request
     */
    public synchronized boolean resume(int request) {
        if (!paused || request == 0 || request == resumed) return false;
        resumed = request;
        starts = 0;
        save();
        return true;
    }

    private Properties load() {
        Properties saved = new Properties();
        if (file == null || !file.isFile()) return saved;
        try (InputStream in = Files.newInputStream(file.toPath())) {
            saved.load(in);
        } catch (IOException | RuntimeException e) {
            saved.clear();
        }
        return saved;
    }

    private void save() {
        if (file == null) return;
        Properties values = new Properties();
        values.setProperty(IDENTITY, identity);
        values.setProperty(STARTS, Integer.toString(starts));
        values.setProperty(RESUMED, Integer.toString(resumed));
        File next = new File(file.getPath() + ".tmp");
        try {
            Files.createDirectories(file.toPath().toAbsolutePath().getParent());
            try (OutputStream out = Files.newOutputStream(next.toPath())) {
                values.store(out, null);
            }
            Files.move(next.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException ignored) {
            // Without the file there is no protection, but the module still works.
        }
    }

    private static int number(Properties values, String key) {
        try {
            return Integer.parseInt(values.getProperty(key, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
