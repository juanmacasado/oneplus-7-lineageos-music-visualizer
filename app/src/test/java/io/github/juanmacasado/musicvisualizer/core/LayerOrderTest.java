// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.function.IntPredicate;
import org.junit.Test;

public final class LayerOrderTest {
    private static final List<String> AOSP =
            List.of("stub", "behind", "notifications", "panel", "reveal", "keyguard", "front");
    private static final List<String> INFINITY =
            List.of("stub", "behind", "notifications", "image", "panel", "reveal", "keyguard");

    private static IntPredicate images(List<String> layers) {
        return at -> layers.get(at).equals("image");
    }

    @Test
    public void staysRightAboveTheScrimWithoutRomImages() {
        assertEquals(2, LayerOrder.overlayIndex(1, 3, images(AOSP)));
    }

    @Test
    public void goesAboveTheRomArtwork() {
        assertEquals(4, LayerOrder.overlayIndex(1, 4, images(INFINITY)));
    }

    @Test
    public void ignoresImagesOverTheLimit() {
        List<String> layers = List.of("behind", "panel", "image", "keyguard");
        assertEquals(1, LayerOrder.overlayIndex(0, 1, images(layers)));
    }

    @Test
    public void noticesAnImageAddedLater() {
        List<String> late = List.of("behind", "overlay", "notifications", "image", "panel");
        assertTrue(LayerOrder.covered(1, 4, images(late)));
        List<String> right = List.of("behind", "notifications", "image", "overlay", "panel");
        assertFalse(LayerOrder.covered(3, 4, images(right)));
    }
}
