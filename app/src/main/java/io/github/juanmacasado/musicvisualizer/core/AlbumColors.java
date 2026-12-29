// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import java.util.Map;

/**
 * The colors an artwork offers, one per album color mode. Both are computed when the artwork loads,
 * so switching modes does not load it again.
 *
 * @param player the color of Android's media player; see {@link AlbumAccent}
 * @param vivid the most striking color; see {@link VividColor}
 */
public record AlbumColors(int player, int vivid) {
    /** Used while there is no artwork. */
    public static final AlbumColors NONE =
            new AlbumColors(Options.DEFAULT_COLOR, Options.DEFAULT_COLOR);

    /** Artwork without any vivid color, such as a gray one, uses the player's color for both. */
    public static AlbumColors fromPopulation(Map<Integer, Integer> population) {
        int player = AlbumAccent.fromPopulation(population);
        return new AlbumColors(player, VividColor.fromPopulation(population).orElse(player));
    }

    public int forMode(PulseColorMode mode) {
        return mode == PulseColorMode.ALBUM_VIVID ? vivid : player;
    }
}
