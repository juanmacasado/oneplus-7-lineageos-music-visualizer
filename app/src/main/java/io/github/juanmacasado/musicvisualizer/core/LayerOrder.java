// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import java.util.function.IntPredicate;

/** Where the overlay goes among the layers of the shade window. */
public final class LayerOrder {
    private LayerOrder() {}

    /**
     * Right above the scrim behind the lock screen or, when the ROM draws an image of its own over
     * it, such as the album artwork of Infinity-X, right above that image.
     *
     * @param behind index of the scrim behind
     * @param limit index of the first layer that must stay above the overlay
     * @param isImage whether the layer at an index is a bare image
     */
    public static int overlayIndex(int behind, int limit, IntPredicate isImage) {
        int index = behind + 1;
        for (int at = index; at < limit; at++) if (isImage.test(at)) index = at + 1;
        return index;
    }

    /** Whether an image was added over an overlay that is already at {@code overlay}. */
    public static boolean covered(int overlay, int limit, IntPredicate isImage) {
        return overlayIndex(overlay, limit, isImage) != overlay + 1;
    }
}
