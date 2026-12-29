// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

/** A made-up spectrum for the settings preview: a beat in the bass and slow waves above it. */
public final class DemoSpectrum {
    private static final int BEAT_MS = 520;

    private DemoSpectrum() {}

    /** Bar levels from 0 to 1 at {@code timeMs}. */
    public static float[] at(long timeMs, int bars) {
        float[] levels = new float[bars];
        double beat = Math.pow(1 - Math.floorMod(timeMs, BEAT_MS) / (double) BEAT_MS, 2);
        double t = timeMs / 1000.0;
        for (int i = 0; i < bars; i++) {
            double x = i / (double) Math.max(1, bars - 1);
            double bass = beat * Math.exp(-8 * x);
            double wave = Math.sin(9 * x + 2.3 * t) * .5 + Math.sin(23 * x - 3.7 * t) * .3;
            double level = .62 - .42 * x + .16 * wave + .32 * bass;
            levels[i] = (float) Math.max(.04, Math.min(1, level));
        }
        return levels;
    }
}
