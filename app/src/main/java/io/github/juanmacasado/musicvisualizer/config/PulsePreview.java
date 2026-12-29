// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.config;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.FrameLayout;
import io.github.juanmacasado.musicvisualizer.core.AlbumColors;
import io.github.juanmacasado.musicvisualizer.core.DemoSpectrum;
import io.github.juanmacasado.musicvisualizer.core.Options;
import io.github.juanmacasado.musicvisualizer.ui.PulseView;

/**
 * The lower part of the lock screen at half size, drawn by the same code as the real one and moved
 * by a made-up spectrum. It never listens to the audio.
 */
@SuppressLint("ViewConstructor") // Created in code only, never inflated from XML.
final class PulsePreview extends FrameLayout {
    static final float SCALE = .5f;
    static final int REAL_HEIGHT_DP = 400;
    private final PulseView pulse;
    private final ArtworkPreview artwork;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::tick;
    private Options options;

    PulsePreview(Context context, Options options) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        artwork = new ArtworkPreview(context, options.blur, options.dim);
        addView(artwork, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        pulse = new PulseView(context);
        pulse.setPivotX(0);
        pulse.setPivotY(0);
        pulse.setScaleX(SCALE);
        pulse.setScaleY(SCALE);
        addView(pulse, new LayoutParams(realWidth(context), realHeight(context)));
        configure(options);
    }

    static int realWidth(Context context) {
        return context.getResources().getDisplayMetrics().widthPixels;
    }

    static int realHeight(Context context) {
        return Math.round(REAL_HEIGHT_DP * context.getResources().getDisplayMetrics().density);
    }

    void configure(Options value) {
        options = value;
        AlbumColors album = AlbumColors.fromPopulation(ArtworkPreview.COLORS);
        int color = value.colorMode.usesArtwork() ? album.forMode(value.colorMode) : value.color;
        pulse.configure(value, color, false);
        artwork.setBlur(value.blur);
        artwork.setDim(value.dim);
        artwork.setSampleVisible(value.art);
    }

    void start() {
        stop();
        tick();
    }

    void stop() {
        main.removeCallbacks(tick);
    }

    private void tick() {
        // With animations turned off in Android, the bars stand still.
        boolean moves = android.animation.ValueAnimator.areAnimatorsEnabled();
        long time = moves ? android.os.SystemClock.uptimeMillis() : 0;
        pulse.data(DemoSpectrum.at(time, options.bars));
        main.postDelayed(tick, 1000 / options.fps);
    }
}
