// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.config;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import io.github.juanmacasado.musicvisualizer.R;
import java.util.Locale;
import java.util.function.IntConsumer;

/** Picks a color with hue, saturation and brightness sliders, or by typing its code. */
final class ColorDialog {
    private static final int[] MAX = {359, 100, 100};
    private static final int[] TITLES = {R.string.hue, R.string.saturation, R.string.brightness};
    private final Widgets ui;
    private final SeekBar[] sliders = new SeekBar[3];
    private final View swatch;
    private final EditText code;
    private boolean updating;
    private int color;

    private ColorDialog(Context context, Widgets ui, int initial) {
        this.ui = ui;
        swatch = new View(context);
        code = new EditText(context);
        color = initial | 0xff000000;
    }

    static String format(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xffffff);
    }

    static void show(Context context, Widgets ui, int initial, IntConsumer onPicked) {
        ColorDialog dialog = new ColorDialog(context, ui, initial);
        AlertDialog window =
                new AlertDialog.Builder(context)
                        .setTitle(R.string.custom_color)
                        .setView(dialog.content(context))
                        .setPositiveButton(
                                R.string.save_color, (d, which) -> onPicked.accept(dialog.color))
                        .setNegativeButton(android.R.string.cancel, null)
                        .create();
        window.show();
        // A half-typed code must not be saved as the previous color.
        dialog.onValid = valid -> window.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(valid);
    }

    private java.util.function.Consumer<Boolean> onValid = valid -> {};

    private View content(Context context) {
        LinearLayout box = ui.column();
        box.setPadding(ui.dp(22), ui.dp(12), ui.dp(22), 0);
        box.addView(
                swatch,
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ui.dp(56)));
        for (int i = 0; i < 3; i++) {
            TextView label = ui.text(context.getString(TITLES[i]), 14, Widgets.PRIMARY);
            ui.add(box, label, 12);
            SeekBar bar = new SeekBar(context);
            bar.setMax(MAX[i]);
            bar.setContentDescription(label.getText());
            bar.setMinimumHeight(ui.dp(48));
            bar.setOnSeekBarChangeListener(
                    new SeekBar.OnSeekBarChangeListener() {
                        @Override
                        public void onProgressChanged(SeekBar s, int value, boolean fromUser) {
                            if (fromUser) fromSliders();
                        }

                        @Override
                        public void onStartTrackingTouch(SeekBar s) {}

                        @Override
                        public void onStopTrackingTouch(SeekBar s) {}
                    });
            sliders[i] = bar;
            ui.add(box, bar, 0);
        }
        code.setSingleLine(true);
        code.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                        | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        code.setTextColor(Widgets.PRIMARY);
        code.setContentDescription(context.getString(R.string.color_code));
        ui.add(box, code, 8);
        showSwatch();
        showSliders();
        code.setText(format(color));
        code.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

                    @Override
                    public void onTextChanged(CharSequence s, int a, int b, int c) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (!updating) fromCode(s.toString());
                    }
                });
        return box;
    }

    private void fromSliders() {
        float[] hsv = {
            sliders[0].getProgress(),
            sliders[1].getProgress() / 100f,
            sliders[2].getProgress() / 100f
        };
        color = Color.HSVToColor(hsv);
        showSwatch();
        updating = true;
        code.setText(format(color));
        updating = false;
        code.setError(null);
        onValid.accept(true);
    }

    private void fromCode(String text) {
        boolean valid = text.matches("#?[0-9a-fA-F]{6}");
        onValid.accept(valid);
        if (!valid) {
            code.setError(ui.context().getString(R.string.color_error));
            return;
        }
        code.setError(null);
        color = 0xff000000 | Integer.parseInt(text.replace("#", ""), 16);
        showSwatch();
        showSliders();
    }

    private void showSwatch() {
        swatch.setBackground(ui.swatch(color, 12));
    }

    private void showSliders() {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        sliders[0].setProgress(Math.round(hsv[0]) % 360);
        sliders[1].setProgress(Math.round(hsv[1] * 100));
        sliders[2].setProgress(Math.round(hsv[2] * 100));
    }
}
