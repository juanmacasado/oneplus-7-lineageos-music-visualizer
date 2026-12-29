// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.juanmacasado.musicvisualizer.material.hct.Hct;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalInt;
import org.junit.Test;

public final class VividColorTest {
    private static final int RED = 0xffe01020, GRAY = 0xff7a7a7a, BLACK = 0xff000000;
    private static final int WHITE = 0xffffffff, SKIN = 0xffc89070, DULL_BLUE = 0xff56607a;

    private static Map<Integer, Integer> population(int... colorAndCount) {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < colorAndCount.length; i += 2)
            map.put(colorAndCount[i], colorAndCount[i + 1]);
        return map;
    }

    private static int vivid(int... colorAndCount) {
        return VividColor.fromPopulation(population(colorAndCount)).orElseThrow();
    }

    @Test
    public void aSmallBrightAreaBeatsALargeDullOne() {
        assertEquals(RED, vivid(DULL_BLUE, 60, GRAY, 20, BLACK, 15, RED, 5));
    }

    @Test
    public void strayPixelsNeverWin() {
        int green = 0xff20a040;
        assertEquals(green, vivid(green, 300, GRAY, 9000, RED, 5));
    }

    @Test
    public void nearbyHuesCountTogether() {
        // The reds together cover more than the blue, though each one covers less.
        int blue = 0xff2040e0, red2 = 0xffe01028, red3 = 0xffe01810;
        int picked = vivid(blue, 40, RED, 25, red2, 25, red3, 25);
        assertTrue(Integer.toHexString(picked), ((picked >> 16) & 0xff) > 0xc0);
    }

    @Test
    public void imagesWithoutVividColorsAreEmpty() {
        assertFalse(vividOf(GRAY, 80, BLACK, 10, WHITE, 10).isPresent());
        assertFalse("skin and wood tones", vividOf(SKIN, 100).isPresent());
        assertFalse("low saturation", vividOf(DULL_BLUE, 100).isPresent());
        assertFalse(VividColor.fromPopulation(Map.of()).isPresent());
    }

    private static OptionalInt vividOf(int... colorAndCount) {
        return VividColor.fromPopulation(population(colorAndCount));
    }

    @Test
    public void lightAndDarkColorsAreTheFallback() {
        int pastel = 0xffffc0e8;
        assertEquals("light", pastel, vivid(pastel, 50, GRAY, 50));
        int darkGreen = 0xff004818;
        double hue = Hct.fromInt(vivid(darkGreen, 50, GRAY, 50)).getHue();
        assertEquals("dark, same hue", Hct.fromInt(darkGreen).getHue(), hue, 4);
    }

    @Test
    public void darkPicksAreLightenedToStayVisible() {
        int blue = vivid(0xff0000ff, 100);
        Hct hct = Hct.fromInt(blue);
        assertEquals(VividColor.MIN_TONE, hct.getTone(), .5);
        assertTrue("still vivid", hct.getChroma() > 60);
        assertEquals("already visible colors stay exact", RED, vivid(RED, 100));
    }

    @Test
    public void colorsWithoutCountsAndMapOrderDoNotMatter() {
        assertEquals(RED, vivid(GRAY, 0, RED, 0));
        int blue = 0xff1020e0;
        assertEquals(vivid(RED, 50, blue, 50), vivid(blue, 50, RED, 50));
    }

    @Test
    public void albumColorsServeEachModeAndFallBackToThePlayer() {
        Map<Integer, Integer> colorful = population(GRAY, 60, RED, 40);
        AlbumColors colors = AlbumColors.fromPopulation(colorful);
        assertEquals(RED, colors.forMode(PulseColorMode.ALBUM_VIVID));
        assertEquals(AlbumAccent.fromPopulation(colorful), colors.forMode(PulseColorMode.ALBUM));
        AlbumColors gray = AlbumColors.fromPopulation(population(GRAY, 100));
        assertEquals(gray.forMode(PulseColorMode.ALBUM), gray.forMode(PulseColorMode.ALBUM_VIVID));
    }
}
