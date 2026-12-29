// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

/** A transparent hole excludes the sensor plus margin from both art and FFT. */
public final class SafeOverlay extends FrameLayout {
    private static final long APPEAR_MS = 250, LEAVE_MS = 300;
    private final Path hole = new Path();
    private boolean leaving;
    public final ArtworkView art;
    public final PulseView pulse;

    public SafeOverlay(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        setFocusableInTouchMode(false);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        art = new ArtworkView(context);
        pulse = new PulseView(context);
        addView(art, new LayoutParams(-1, -1));
        addView(pulse, new LayoutParams(-1, -1));
        setVisibility(GONE);
    }

    /** Fades in, or back in when it was leaving. */
    public void show() {
        if (getVisibility() == VISIBLE && !leaving) return;
        animate().cancel();
        leaving = false;
        if (getVisibility() != VISIBLE) setAlpha(0f);
        setVisibility(VISIBLE);
        animate().alpha(1).setDuration(APPEAR_MS);
    }

    /** Fades out because the music stopped, then drops the artwork. Never used for safety. */
    public void leave() {
        if (getVisibility() != VISIBLE || leaving) return;
        animate().cancel();
        leaving = true;
        animate().alpha(0).setDuration(LEAVE_MS).withEndAction(this::hideNow);
    }

    /** Hides at once: PIN, fingerprint, unlocking and every other safety boundary use this. */
    public void hideNow() {
        animate().cancel();
        setVisibility(INVISIBLE);
        setAlpha(1f);
        if (!leaving) return;
        leaving = false;
        // This can run inside a SystemUI callback, so the rest waits.
        post(() -> {
            if (getVisibility() == VISIBLE) return;
            art.clear();
            pulse.clear();
        });
    }

    public void sensor(Rect displayBounds) {
        int[] pos = new int[2];
        getLocationOnScreen(pos);
        RectF r = new RectF(displayBounds);
        r.offset(-pos[0], -pos[1]);
        float extra = 24 * getResources().getDisplayMetrics().density;
        r.inset(-extra, -extra);
        hole.reset();
        hole.addOval(r, Path.Direction.CW);
        invalidate();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        int save = canvas.save();
        canvas.clipOutPath(hole);
        super.dispatchDraw(canvas);
        canvas.restoreToCount(save);
    }
}
