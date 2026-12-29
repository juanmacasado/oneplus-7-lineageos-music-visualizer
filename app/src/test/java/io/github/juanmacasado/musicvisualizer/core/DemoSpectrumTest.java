// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import org.junit.Test;

public final class DemoSpectrumTest {
    @Test
    public void levelsStayInRangeAndMove() {
        for (int bars : new int[] {8, 32, 96}) {
            for (long time = -1000; time < 5000; time += 37) {
                float[] levels = DemoSpectrum.at(time, bars);
                assertEquals(bars, levels.length);
                for (float level : levels) assertTrue(level > 0 && level <= 1);
            }
        }
        assertFalse(Arrays.equals(DemoSpectrum.at(0, 32), DemoSpectrum.at(200, 32)));
    }
}
