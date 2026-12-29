// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import java.util.Map;
import java.util.Set;

/**
 * Immutable, bounded snapshot of the user's settings; invalid values keep conservative defaults.
 *
 * <p>Each setting is declared once below with its key, default and range. The settings screen and
 * the SystemUI side both use these declarations.
 */
public final class Options {
    /** A boolean setting. */
    public record Flag(String key, boolean defaultValue) {
        boolean read(Map<String, ?> values) {
            return values.get(key) instanceof Boolean value ? value : defaultValue;
        }
    }

    /** An integer setting clamped to {@code [min, max]}. */
    public record Range(String key, int defaultValue, int min, int max) {
        int read(Map<String, ?> values) {
            return values.get(key) instanceof Integer value
                    ? Math.max(min, Math.min(max, value))
                    : defaultValue;
        }
    }

    /** A text setting; anything but a string takes the default. */
    public record Text(String key, String defaultValue) {
        String read(Map<String, ?> values) {
            return values.get(key) instanceof String value ? value : defaultValue;
        }
    }

    public static final int DEFAULT_COLOR = 0xff80cbc4;

    public static final Flag ART = new Flag("art", false);
    public static final Flag PULSE = new Flag("pulse", false);

    /** Before 0.4: true meant the album color. Read only when {@link #COLOR_MODE} is unset. */
    public static final Flag LEGACY_ALBUM_COLORS = new Flag("albumColors", true);

    /** Until 0.4.0-beta.1. Read only when {@link #PLAYERS} is unset. */
    public static final Flag LEGACY_POWERAMP_ONLY = new Flag("powerampOnly", false);

    /** Package names separated by commas; empty means every player. */
    public static final Text PLAYERS = new Text("players", "");

    public static final Flag PREFER_PLAYER_SESSION = new Flag("preferPlayerSession", false);
    public static final Range BLUR = new Range("blur", 100, 0, 200);
    public static final Range DIM = new Range("dim", 45, 0, 100);
    public static final Range BARS = new Range("bars", 32, 8, 96);
    public static final Range HEIGHT_DP = new Range("heightDp", 280, 24, 320);
    public static final Range BOTTOM_DP = new Range("bottomDp", 0, 0, 320);
    public static final Range GAP_PERCENT = new Range("gapPercent", 30, 0, 85);
    public static final Range RADIUS_DP = new Range("radiusDp", 3, 0, 24);
    public static final Range FPS = new Range("fps", 15, 10, 30);
    public static final Range GAIN_PERCENT = new Range("gainPercent", 100, 25, 400);
    public static final Range STYLE =
            new Range("style", PulseStyleId.SOLID.id, 0, PulseStyleId.values().length - 1);
    public static final Range HAPTICS =
            new Range("bassHaptics", HapticsMode.OFF.id, 0, HapticsMode.values().length - 1);
    public static final Range COLOR_MODE =
            new Range("colorMode", PulseColorMode.ALBUM.id, 0, PulseColorMode.values().length - 1);

    /** Any int is accepted; the color is always made opaque. */
    public static final Range COLOR =
            new Range("color", DEFAULT_COLOR, Integer.MIN_VALUE, Integer.MAX_VALUE);

    /** The keys "Restore recommended look" removes: everything about how the effects look. */
    public static final Set<String> LOOK =
            Set.of(
                    BLUR.key(),
                    DIM.key(),
                    BARS.key(),
                    HEIGHT_DP.key(),
                    BOTTOM_DP.key(),
                    GAP_PERCENT.key(),
                    RADIUS_DP.key(),
                    FPS.key(),
                    GAIN_PERCENT.key(),
                    STYLE.key(),
                    COLOR_MODE.key(),
                    COLOR.key(),
                    LEGACY_ALBUM_COLORS.key());

    /**
     * Both effects off. Used until SystemUI has read the settings and whenever they cannot be read,
     * so an unreadable configuration never turns the effects on.
     */
    public static final Options DISABLED =
            new Options(Map.of(ART.key(), false, PULSE.key(), false));

    public final boolean art, pulse, preferPlayerSession;
    public final Players players;
    public final PulseStyleId style;
    public final PulseColorMode colorMode;
    public final HapticsMode haptics;
    public final int blur, dim, bars, heightDp, bottomDp, gapPercent, radiusDp, fps, color;
    public final float gain;

    public Options(Map<String, ?> values) {
        art = ART.read(values);
        pulse = PULSE.read(values);
        players =
                Players.parse(
                        !values.containsKey(PLAYERS.key()) && LEGACY_POWERAMP_ONLY.read(values)
                                ? "com.maxmpz.audioplayer"
                                : PLAYERS.read(values));
        preferPlayerSession = PREFER_PLAYER_SESSION.read(values);
        blur = BLUR.read(values);
        dim = DIM.read(values);
        bars = BARS.read(values);
        heightDp = HEIGHT_DP.read(values);
        bottomDp = BOTTOM_DP.read(values);
        gapPercent = GAP_PERCENT.read(values);
        radiusDp = RADIUS_DP.read(values);
        fps = FPS.read(values);
        color = COLOR.read(values) | 0xff000000;
        gain = GAIN_PERCENT.read(values) / 100f;
        style = PulseStyleId.of(STYLE.read(values));
        haptics = HapticsMode.of(HAPTICS.read(values));
        colorMode =
                values.get(COLOR_MODE.key()) instanceof Integer
                        ? PulseColorMode.of(COLOR_MODE.read(values))
                        : LEGACY_ALBUM_COLORS.read(values)
                                ? PulseColorMode.ALBUM
                                : PulseColorMode.CUSTOM;
    }
}
