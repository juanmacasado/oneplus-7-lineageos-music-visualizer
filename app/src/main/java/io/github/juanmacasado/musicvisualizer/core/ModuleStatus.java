// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What the module inside SystemUI tells the settings app about itself. It never contains media
 * titles or other personal data, because users paste it into public bug reports.
 *
 * @param state what the module is doing
 * @param problem why it stopped, or empty
 * @param render the last lock screen decision, such as {@code artwork visible}
 * @param pulse whether the audio capture works, or empty before the first try
 * @param modulePath the APK this code was loaded from, which differs from the installed one until
 *     SystemUI restarts after an update
 */
public record ModuleStatus(
        State state, String problem, String render, String pulse, String modulePath) {
    public enum State {
        /** Loaded; the lock screen or the settings are not ready yet. */
        WAITING,
        /** Running with the user's settings. */
        ACTIVE,
        /** SystemUI does not match the contract; no hooks were installed. */
        INCOMPATIBLE,
        /** An error turned the module off until SystemUI restarts. */
        STOPPED,
        /** {@link StartupGuard} kept the module off. */
        PAUSED,
        /** Paused, but the next SystemUI start will run the module again. */
        RESUMING
    }

    private static final int MAX_LENGTH = 300;

    public ModuleStatus {
        problem = clean(problem);
        render = clean(render);
        pulse = clean(pulse);
        modulePath = clean(modulePath);
    }

    public Map<String, String> toMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("state", state.name());
        map.put("problem", problem);
        map.put("render", render);
        map.put("pulse", pulse);
        map.put("modulePath", modulePath);
        return map;
    }

    /** Returns null when the state is missing or unknown, for example from a newer version. */
    public static ModuleStatus fromMap(Map<String, String> map) {
        for (State state : State.values()) {
            if (state.name().equals(map.get("state")))
                return new ModuleStatus(
                        state,
                        map.get("problem"),
                        map.get("render"),
                        map.get("pulse"),
                        map.get("modulePath"));
        }
        return null;
    }

    /**
     * Describes an error without its message, which could contain anything, except for reflection
     * errors, whose message names the missing SystemUI member. Adds the module's own code line.
     */
    public static String describe(Throwable error) {
        StringBuilder text = new StringBuilder(error.getClass().getSimpleName());
        if (error instanceof ReflectiveOperationException && error.getMessage() != null)
            text.append(": ").append(error.getMessage());
        for (StackTraceElement frame : error.getStackTrace()) {
            if (!frame.getClassName().contains(".musicvisualizer.")) continue;
            text.append(" at ").append(frame.getFileName()).append(':');
            text.append(frame.getLineNumber());
            break;
        }
        return text.toString();
    }

    private static String clean(String value) {
        if (value == null) return "";
        String line = value.replace('\n', ' ').strip();
        return line.length() <= MAX_LENGTH ? line : line.substring(0, MAX_LENGTH);
    }
}
