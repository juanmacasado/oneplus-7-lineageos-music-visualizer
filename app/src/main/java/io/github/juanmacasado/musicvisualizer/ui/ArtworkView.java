// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import io.github.juanmacasado.musicvisualizer.core.Options;

/**
 * Only this owned layer is modified; SystemUI wallpaper and scrim properties are untouched. A new
 * artwork fades in over the previous one, which stays opaque below, so the wallpaper never shines
 * through between two songs.
 */
public final class ArtworkView extends FrameLayout {
    static final long FADE_MS = 350;
    private final ImageView previous, image;
    private final View dim;

    /** The artwork asked for, and the one on screen, which differ while it fades out. */
    private Bitmap current, shown;

    public ArtworkView(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        previous = layer(context);
        image = layer(context);
        dim = new View(context);
        dim.setBackgroundColor(0xff000000);
        addView(previous, new LayoutParams(-1, -1));
        addView(image, new LayoutParams(-1, -1));
        addView(dim, new LayoutParams(-1, -1));
        previous.setVisibility(GONE);
        setVisibility(GONE);
    }

    private static ImageView layer(Context context) {
        ImageView view = new ImageView(context);
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        return view;
    }

    public void configure(Options o) {
        RenderEffect blur =
                o.blur == 0
                        ? null
                        : RenderEffect.createBlurEffect(o.blur, o.blur, Shader.TileMode.CLAMP);
        previous.setRenderEffect(blur);
        image.setRenderEffect(blur);
        dim.setAlpha(o.dim / 100f);
    }

    /** Fades to {@code bitmap}, or out when it is null. */
    public void setBitmap(Bitmap bitmap) {
        if (current == bitmap) return;
        Bitmap old = current;
        current = bitmap;
        if (bitmap == null) {
            animate().alpha(0).setDuration(FADE_MS).withEndAction(this::clear);
            return;
        }
        animate().cancel();
        image.animate().cancel();
        if (old == null && getVisibility() != VISIBLE) {
            image.setImageBitmap(bitmap);
            image.setAlpha(1f);
            setAlpha(0f);
            setVisibility(VISIBLE);
        } else {
            // The image still shown moves below; it may be fading out after a pause.
            // ImageView reuses its drawable, so the bitmap is handed over, not the drawable.
            previous.setImageBitmap(shown);
            previous.setVisibility(VISIBLE);
            image.setImageBitmap(bitmap);
            image.setAlpha(0f);
            image.animate().alpha(1).setDuration(FADE_MS).withEndAction(this::dropPrevious);
        }
        shown = bitmap;
        animate().alpha(1).setDuration(FADE_MS);
    }

    private void dropPrevious() {
        previous.setVisibility(GONE);
        previous.setImageDrawable(null);
    }

    /** Removes the artwork at once. */
    public void clear() {
        current = shown = null;
        animate().cancel();
        image.animate().cancel();
        dropPrevious();
        image.setImageDrawable(null);
        image.setAlpha(1f);
        setAlpha(1f);
        setVisibility(GONE);
    }
}
