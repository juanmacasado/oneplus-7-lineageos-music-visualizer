// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import io.github.juanmacasado.musicvisualizer.core.LevelSmoother;
import io.github.juanmacasado.musicvisualizer.core.Options;
import io.github.juanmacasado.musicvisualizer.core.PulseColors;
import io.github.juanmacasado.musicvisualizer.core.PulseLayout;
import io.github.juanmacasado.musicvisualizer.core.PulseStyleId;
import io.github.juanmacasado.musicvisualizer.ui.pulse.PulseFrame;
import io.github.juanmacasado.musicvisualizer.ui.pulse.PulseRenderer;
import io.github.juanmacasado.musicvisualizer.ui.pulse.PulseRenderers;

/**
 * Draws Pulse in the selected style. It redraws only while bars move or the style is still
 * animating, at most at the frame rate from the settings.
 */
public final class PulseView extends View {
    private static final long COLOR_FADE_MS = ArtworkView.FADE_MS;
    private final LevelSmoother smoother = new LevelSmoother();
    private final PulseFrame frame = new PulseFrame();
    private Options options;
    private PulseStyleId style;
    private PulseRenderer renderer;
    private PulseLayout layout;
    private int layoutWidth = -1, layoutHeight = -1;
    private int tint = Options.DEFAULT_COLOR, tintBefore = tint, accent;
    private long lastDraw, tintChanged;

    public PulseView(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        setWillNotDraw(false);
    }

    /**
     * @param color the album or custom color, which the caller picks because album colors depend on
     *     lock screen privacy
     * @param smooth whether to fade to the color, for example between two songs
     */
    public void configure(Options value, int color, boolean smooth) {
        if (options == null || options.bars != value.bars) smoother.resize(value.bars);
        if (value.style != style) {
            style = value.style;
            renderer = PulseRenderers.create(style);
        }
        options = value;
        long now = SystemClock.uptimeMillis();
        if (!smooth) tintBefore = color;
        else if (color != tint) {
            tintBefore = tint(now);
            tintChanged = now;
        }
        tint = color;
        accent = getContext().getColor(android.R.color.system_accent1_100);
        layout = null;
        invalidate();
    }

    private int tint(long now) {
        return tintBefore == tint
                ? tint
                : PulseColors.mix(tintBefore, tint, (now - tintChanged) / (float) COLOR_FADE_MS);
    }

    public void data(float[] bands) {
        if (smoother.accept(bands, SystemClock.uptimeMillis())) invalidate();
    }

    public void clear() {
        smoother.clear();
        if (renderer != null) renderer.reset();
        lastDraw = 0;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (options == null || renderer == null || getVisibility() != VISIBLE) return;
        long now = SystemClock.uptimeMillis();
        float dt = lastDraw == 0 ? 1f / options.fps : Math.min(.1f, (now - lastDraw) / 1000f);
        lastDraw = now;
        if (layout == null || layoutWidth != getWidth() || layoutHeight != getHeight()) {
            layoutWidth = getWidth();
            layoutHeight = getHeight();
            layout =
                    PulseLayout.of(
                            layoutWidth,
                            layoutHeight,
                            getResources().getDisplayMetrics().density,
                            options);
        }
        if (layout.count == 0 || layout.maxHeight <= 0) return;
        boolean moving = smoother.step(now, dt);
        frame.levels = smoother.levels();
        frame.layout = layout;
        frame.color = PulseColors.resolve(options.colorMode, tint(now), accent, now);
        frame.dt = dt;
        frame.uptimeMs = now;
        boolean animating = renderer.draw(canvas, frame);
        if (moving || animating) postInvalidateDelayed(1000 / options.fps);
    }
}
