// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.config;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** The building blocks of the black settings screen and its dialogs. */
final class Widgets {
    static final int PRIMARY = 0xfff1f5f4, SECONDARY = 0xffa7b1ae, ACCENT = 0xff83e5cd;
    private static final int BORDER = 0xff2c3232;
    private final Context context;

    Widgets(Context context) {
        this.context = context;
    }

    Context context() {
        return context;
    }

    int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    LinearLayout column() {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    TextView text(String value, int size, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    Button button(String label) {
        Button button = new Button(context);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(ACCENT);
        button.setMinHeight(dp(48));
        button.setBackground(outline(12, true));
        return button;
    }

    /** A bordered card with a heading. */
    LinearLayout section(LinearLayout parent, String heading, int top) {
        LinearLayout card = column();
        card.setBackground(outline(18, true));
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        TextView label = text(heading, 18, PRIMARY);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        label.setAccessibilityHeading(true);
        card.addView(label);
        add(parent, card, top);
        return card;
    }

    /** A tappable row with a title and its current value, which the result sets. */
    TextView row(LinearLayout parent, String title, String value, View.OnClickListener onClick) {
        LinearLayout row = column();
        row.setMinimumHeight(dp(56));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackgroundResource(android.R.drawable.list_selector_background);
        row.addView(text(title, 15, PRIMARY));
        TextView current = text(value, 14, ACCENT);
        row.addView(current);
        row.setOnClickListener(onClick);
        add(parent, row, 10);
        return current;
    }

    GradientDrawable outline(int radius, boolean border) {
        GradientDrawable shape = swatch(Color.BLACK, radius);
        if (border) shape.setStroke(dp(1), BORDER);
        return shape;
    }

    GradientDrawable swatch(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    void add(LinearLayout parent, View child, int top) {
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(top);
        parent.addView(child, params);
    }
}
