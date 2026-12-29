// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/** The players the effects appear for: every player, or only the listed packages. */
public record Players(Set<String> packages) {
    public static final Players ALL = new Players(Set.of());

    public Players {
        packages = Collections.unmodifiableSet(new TreeSet<>(packages));
    }

    /** Reads a comma-separated list. Anything that is not a package name is ignored. */
    public static Players parse(String list) {
        Set<String> result = new TreeSet<>();
        for (String name : list.split(",")) {
            if (name.matches("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) result.add(name);
        }
        return new Players(result);
    }

    public static Players of(Collection<String> packages) {
        return parse(String.join(",", packages));
    }

    public boolean all() {
        return packages.isEmpty();
    }

    public boolean allows(String player) {
        return all() || packages.contains(player);
    }

    /** The inverse of {@link #parse}. */
    public String format() {
        return String.join(",", packages);
    }
}
