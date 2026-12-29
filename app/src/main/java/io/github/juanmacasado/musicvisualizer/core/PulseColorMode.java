// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

/** Where the Pulse color comes from. The ids are stored in the settings: never reorder them. */
public enum PulseColorMode {
    /** The color the user typed. */
    CUSTOM(0),
    /** The media player's Material You color, when lock screen privacy allows it. */
    ALBUM(1),
    /** The system's Material You accent color. */
    ACCENT(2),
    /** A hue that keeps cycling through the color wheel. */
    LAVA_LAMP(3),
    /** The most striking color of the artwork, when lock screen privacy allows it. */
    ALBUM_VIVID(4);

    public final int id;

    PulseColorMode(int id) {
        this.id = id;
    }

    /** Whether the color comes from the album artwork. */
    public boolean usesArtwork() {
        return this == ALBUM || this == ALBUM_VIVID;
    }

    /** Unknown ids fall back to the album color, the default. */
    public static PulseColorMode of(int id) {
        for (PulseColorMode mode : values()) if (mode.id == id) return mode;
        return ALBUM;
    }
}
