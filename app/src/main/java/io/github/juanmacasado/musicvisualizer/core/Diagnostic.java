// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * The text the user can paste into a bug report. English, short and free of personal data: no media
 * titles, player names, accounts or serials.
 */
public final class Diagnostic {
    private Diagnostic() {}

    /**
     * @param buildTime when the ROM was built, in milliseconds
     * @param status the module's last answer, or null when it did not answer
     * @param outdated whether SystemUI still runs a previous version
     */
    public static String report(
            String version,
            String rom,
            long buildTime,
            ModuleStatus status,
            boolean outdated,
            Options o) {
        StringBuilder text = new StringBuilder("LineageOS Music Visualizer ").append(version);
        line(text, "ROM", rom);
        String built =
                DateTimeFormatter.ISO_LOCAL_DATE
                        .withZone(ZoneOffset.UTC)
                        .format(Instant.ofEpochMilli(buildTime));
        line(text, "ROM build date", built);
        if (status == null) {
            line(text, "Status", "no answer from SystemUI");
        } else {
            line(text, "Status", status.state() + (outdated ? " (previous version)" : ""));
            line(text, "Problem", status.problem());
            line(text, "Lock screen", status.render());
            line(text, "Audio capture", status.pulse());
        }
        line(text, "Artwork", (o.art ? "on" : "off") + ", blur " + o.blur + ", dim " + o.dim);
        String pulse =
                String.format(
                        Locale.ROOT,
                        "%s, %s, color %s, %d bars, %d dp, %d fps, vibration %s",
                        o.pulse ? "on" : "off",
                        o.style,
                        o.colorMode,
                        o.bars,
                        o.heightDp,
                        o.fps,
                        o.haptics);
        line(text, "Pulse", pulse);
        if (o.preferPlayerSession) line(text, "Audio session", "player");
        if (!o.players.all()) line(text, "Players", o.players.packages().size() + " chosen");
        return text.toString();
    }

    private static void line(StringBuilder text, String name, String value) {
        if (!value.isEmpty()) text.append('\n').append(name).append(": ").append(value);
    }
}
