// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import io.github.juanmacasado.musicvisualizer.material.hct.Hct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/**
 * The most striking color of an artwork, as the lock screen visualizer of CyanogenMod and LineageOS
 * picked it: the "vibrant" swatch of Android's Palette library, then the light and the dark one.
 *
 * <p>The filter, ranges and weights are Palette's (Apache-2.0); see NOTICE. Two things differ.
 * Palette reduces the image to 16 colors, which dulls small bright areas. This class reads the
 * finer set Android already computed, and measures how common a color is by its whole hue. It also
 * lightens very dark picks, such as pure blue, which would be hard to see on the dimmed artwork.
 */
public final class VividColor {
    static final double MIN_TONE = 45;

    /** A hue must cover this share of the image, so a few stray pixels never win. */
    static final double MIN_SHARE = .01;

    private static final double MIN_SATURATION = .35;
    private static final double SATURATION_WEIGHT = .24, LIGHTNESS_WEIGHT = .52, COUNT_WEIGHT = .24;
    private static final double HUE_WINDOW = 15;

    /** Lowest, ideal and highest HSL lightness of the vibrant, light and dark vibrant targets. */
    private static final double[][] TARGETS = {{.3, .5, .7}, {.55, .74, 1}, {0, .26, .45}};

    private record Swatch(int color, double hue, double saturation, double lightness, int count) {}

    private VividColor() {}

    /**
     * @param population the image's colors and how many pixels each covers
     * @return the opaque color, or empty when the image has no vivid color, such as a gray one
     */
    public static OptionalInt fromPopulation(Map<Integer, Integer> population) {
        double total = 0;
        List<Swatch> swatches = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : population.entrySet()) {
            // Colors without counts all weigh the same.
            Swatch swatch = swatch(entry.getKey(), Math.max(1, entry.getValue()));
            total += swatch.count;
            if (allowed(swatch)) swatches.add(swatch);
        }
        for (double[] target : TARGETS) {
            Swatch best = best(swatches, target, total);
            if (best != null) return OptionalInt.of(legible(best.color));
        }
        return OptionalInt.empty();
    }

    private static Swatch best(List<Swatch> swatches, double[] target, double total) {
        List<Swatch> candidates = new ArrayList<>();
        for (Swatch s : swatches) {
            if (s.saturation >= MIN_SATURATION
                    && s.lightness >= target[0]
                    && s.lightness <= target[2]) candidates.add(s);
        }
        double[] nearby = new double[candidates.size()];
        double most = 0;
        for (int i = 0; i < nearby.length; i++) {
            for (Swatch other : candidates) {
                double distance = Math.abs(candidates.get(i).hue - other.hue);
                if (Math.min(distance, 360 - distance) <= HUE_WINDOW) nearby[i] += other.count;
            }
            most = Math.max(most, nearby[i]);
        }
        Swatch best = null;
        double bestScore = 0;
        for (int i = 0; i < nearby.length; i++) {
            if (nearby[i] < MIN_SHARE * total) continue;
            Swatch s = candidates.get(i);
            double score =
                    SATURATION_WEIGHT * s.saturation
                            + LIGHTNESS_WEIGHT * (1 - Math.abs(s.lightness - target[1]))
                            + COUNT_WEIGHT * nearby[i] / most;
            // Ties go to the larger color value, so the result does not depend on map order.
            if (best == null || score > bestScore || (score == bestScore && s.color > best.color)) {
                best = s;
                bestScore = score;
            }
        }
        return best;
    }

    /** Palette's filter: no near-black, near-white or skin and wood tones. */
    private static boolean allowed(Swatch s) {
        boolean skin = s.hue >= 10 && s.hue <= 37 && s.saturation <= .82;
        return s.lightness > .05 && s.lightness < .95 && !skin;
    }

    private static int legible(int color) {
        Hct hct = Hct.fromInt(color);
        return hct.getTone() >= MIN_TONE
                ? color | 0xff000000
                : Hct.from(hct.getHue(), hct.getChroma(), MIN_TONE).toInt();
    }

    private static Swatch swatch(int color, int count) {
        double r = ((color >> 16) & 0xff) / 255.0;
        double g = ((color >> 8) & 0xff) / 255.0;
        double b = (color & 0xff) / 255.0;
        double max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        double lightness = (max + min) / 2, range = max - min;
        if (range == 0) return new Swatch(color, 0, 0, lightness, count);
        double hue;
        if (max == r) hue = (g - b) / range;
        else if (max == g) hue = (b - r) / range + 2;
        else hue = (r - g) / range + 4;
        double saturation = range / (1 - Math.abs(2 * lightness - 1));
        return new Swatch(color, (hue * 60 + 360) % 360, saturation, lightness, count);
    }
}
