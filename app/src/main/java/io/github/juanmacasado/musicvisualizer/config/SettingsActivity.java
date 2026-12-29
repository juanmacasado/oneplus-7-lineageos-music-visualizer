// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.config;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import io.github.juanmacasado.musicvisualizer.R;
import io.github.juanmacasado.musicvisualizer.core.BuildFlavor;
import io.github.juanmacasado.musicvisualizer.core.Options;
import io.github.juanmacasado.musicvisualizer.core.PulseColorMode;
import io.github.juanmacasado.musicvisualizer.core.PulseStyleId;
import io.github.juanmacasado.musicvisualizer.core.TargetPolicy;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

public final class SettingsActivity extends Activity {
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Map<String, Integer> pendingSliders = new HashMap<>();
    private final Runnable saveSliders = this::flushSliders;
    private SharedPreferences prefs;
    private StatusCard status;
    private Widgets ui;
    private ArtworkPreview artworkPreview;
    private PulsePreview pulsePreview;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(ConfigProvider.PREFS, MODE_PRIVATE);
        ui = new Widgets(this);

        ScrollView scroll = new ScrollView(this);
        // The id keeps the scroll position when the screen is created again.
        scroll.setId(R.id.settings_scroll);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFillViewport(true);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets safe =
                    insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
        LinearLayout layout = ui.column();
        layout.setPadding(ui.dp(20), ui.dp(22), ui.dp(20), ui.dp(24));
        layout.setBackgroundColor(Color.BLACK);
        scroll.addView(
                layout,
                new ScrollView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);
        scroll.requestApplyInsets();

        TextView title = ui.text(getString(R.string.app_name), 27, Widgets.PRIMARY);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setAccessibilityHeading(true);
        layout.addView(title);
        ui.add(layout, ui.text(getString(R.string.settings_subtitle), 14, Widgets.SECONDARY), 6);
        if (!TargetPolicy.isSupported(Build.VERSION.SDK_INT, BuildFlavor.read())) {
            ui.add(layout, ui.text(getString(R.string.unsupported_device), 14, Widgets.ACCENT), 10);
        } else {
            status = addStatus(ui.section(layout, getString(R.string.section_status), 24));
        }

        Options options = new Options(prefs.getAll());
        LinearLayout artwork = ui.section(layout, getString(R.string.section_artwork), 24);
        toggle(artwork, getString(R.string.artwork_toggle), Options.ART, options.art);
        ui.add(
                artwork,
                ui.text(getString(R.string.artwork_privacy_note), 13, Widgets.SECONDARY),
                2);
        ui.add(artwork, ui.text(getString(R.string.preview), 13, Widgets.SECONDARY), 6);
        artworkPreview = new ArtworkPreview(this, options.blur, options.dim);
        artworkPreview.setBackground(ui.outline(12, false));
        artworkPreview.setClipToOutline(true);
        LinearLayout.LayoutParams previewSize =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(120));
        previewSize.topMargin = ui.dp(8);
        artwork.addView(artworkPreview, previewSize);
        slider(
                artwork,
                getString(R.string.blur),
                Options.BLUR,
                options.blur,
                R.string.value_percent);
        slider(
                artwork,
                getString(R.string.dimming),
                Options.DIM,
                options.dim,
                R.string.value_percent);

        LinearLayout pulse = ui.section(layout, getString(R.string.section_pulse), 18);
        toggle(pulse, getString(R.string.pulse_toggle), Options.PULSE, options.pulse);
        pulsePreview = new PulsePreview(this, options);
        pulsePreview.setBackground(ui.outline(12, true));
        pulsePreview.setClipToOutline(true);
        LinearLayout.LayoutParams pulseSize =
                new LinearLayout.LayoutParams(
                        Math.round(PulsePreview.realWidth(this) * PulsePreview.SCALE),
                        Math.round(PulsePreview.realHeight(this) * PulsePreview.SCALE));
        pulseSize.topMargin = ui.dp(8);
        pulseSize.gravity = Gravity.CENTER_HORIZONTAL;
        pulse.addView(pulsePreview, pulseSize);
        choice(
                pulse,
                getString(R.string.pulse_style),
                Options.STYLE,
                options.style.id,
                new int[] {
                    R.string.style_solid,
                    R.string.style_fading_blocks,
                    R.string.style_neon,
                    R.string.style_meter,
                    R.string.style_minimal_wave,
                    R.string.style_sparkles,
                    R.string.style_matrix,
                    R.string.style_particles,
                    R.string.style_waveform
                });
        choice(
                pulse,
                getString(R.string.pulse_color),
                Options.COLOR_MODE,
                options.colorMode.id,
                new int[] {
                    R.string.color_custom,
                    R.string.color_album,
                    R.string.color_accent,
                    R.string.color_lava_lamp,
                    R.string.color_album_vivid
                },
                PulseColorMode.ALBUM.id,
                PulseColorMode.ALBUM_VIVID.id,
                PulseColorMode.ACCENT.id,
                PulseColorMode.LAVA_LAMP.id,
                PulseColorMode.CUSTOM.id);
        ui.row(
                pulse,
                getString(R.string.custom_color),
                ColorDialog.format(options.color),
                view ->
                        ColorDialog.show(
                                this,
                                ui,
                                options.color,
                                color -> {
                                    // Picking a color also selects the mode that uses it.
                                    prefs.edit()
                                            .putInt(Options.COLOR.key(), color)
                                            .putInt(
                                                    Options.COLOR_MODE.key(),
                                                    PulseColorMode.CUSTOM.id)
                                            .apply();
                                    notifySettingsChanged();
                                    recreate();
                                }));
        slider(pulse, getString(R.string.bars), Options.BARS, options.bars, R.string.value_plain);
        slider(
                pulse,
                getString(R.string.maximum_height),
                Options.HEIGHT_DP,
                options.heightDp,
                R.string.value_dp);
        slider(
                pulse,
                getString(R.string.bottom_offset),
                Options.BOTTOM_DP,
                options.bottomDp,
                R.string.value_dp);
        slider(
                pulse,
                getString(R.string.bar_spacing),
                Options.GAP_PERCENT,
                options.gapPercent,
                R.string.value_percent);
        slider(
                pulse,
                getString(R.string.corner_radius),
                Options.RADIUS_DP,
                options.radiusDp,
                R.string.value_dp);
        slider(
                pulse,
                getString(R.string.updates_per_second),
                Options.FPS,
                options.fps,
                R.string.value_plain);
        slider(
                pulse,
                getString(R.string.visual_gain),
                Options.GAIN_PERCENT,
                Math.round(options.gain * 100),
                R.string.value_percent);
        choice(
                pulse,
                getString(R.string.bass_haptics),
                Options.HAPTICS,
                options.haptics.id,
                new int[] {
                    R.string.haptics_off,
                    R.string.haptics_with_pulse,
                    R.string.haptics_while_playing
                });
        ui.add(pulse, ui.text(getString(R.string.bass_haptics_note), 13, Widgets.SECONDARY), 2);
        toggle(
                pulse,
                getString(R.string.prefer_player_session),
                Options.PREFER_PLAYER_SESSION,
                options.preferPlayerSession);
        Button restore = ui.button(getString(R.string.restore_look));
        ui.add(pulse, restore, 12);
        restore.setOnClickListener(view -> askToRestore());

        LinearLayout playback = ui.section(layout, getString(R.string.section_playback), 18);
        TextView[] shownFor = {null};
        shownFor[0] =
                ui.row(
                        playback,
                        getString(R.string.players),
                        PlayerPicker.summary(this, options.players),
                        view ->
                                PlayerPicker.show(
                                        this,
                                        currentOptions().players,
                                        players -> {
                                            prefs.edit()
                                                    .putString(
                                                            Options.PLAYERS.key(), players.format())
                                                    .apply();
                                            shownFor[0].setText(
                                                    PlayerPicker.summary(this, players));
                                            notifySettingsChanged();
                                        }));
        Button stop = ui.button(getString(R.string.disable_effects));
        ui.add(playback, stop, 12);
        stop.setOnClickListener(view -> {
            flushSliders();
            prefs.edit()
                    .putBoolean(Options.ART.key(), false)
                    .putBoolean(Options.PULSE.key(), false)
                    .apply();
            notifySettingsChanged();
            recreate();
        });
        ui.add(layout, ui.text(getString(R.string.footer_hint), 13, Widgets.SECONDARY), 18);
        ui.add(
                layout,
                ui.text(getString(R.string.version_line, versionName()), 12, Widgets.SECONDARY),
                10);
    }

    private StatusCard addStatus(LinearLayout card) {
        TextView state = ui.text("", 15, Widgets.ACCENT);
        TextView detail = ui.text("", 13, Widgets.SECONDARY);
        ui.add(card, state, 8);
        ui.add(card, detail, 4);
        Button retry = ui.button(getString(R.string.status_try_again));
        ui.add(card, retry, 12);
        Button copy = ui.button(getString(R.string.status_copy));
        ui.add(card, copy, 12);
        StatusCard result = new StatusCard(this, prefs, state, detail, retry);
        copy.setOnClickListener(view -> result.copyDiagnostic(versionName()));
        return result;
    }

    /**
     * A row showing the current choice; tapping it opens a single-choice dialog. {@code labels[i]}
     * names the setting value {@code i}, matching the ids of {@link PulseStyleId} and {@link
     * PulseColorMode}. The dialog lists the values in {@code order}, or by value without one.
     */
    private void choice(
            LinearLayout parent,
            String title,
            Options.Range setting,
            int value,
            int[] labels,
            int... order) {
        int[] values = order.length > 0 ? order : IntStream.range(0, labels.length).toArray();
        int[] selected = {value};
        TextView[] current = {null};
        current[0] =
                ui.row(
                        parent,
                        title,
                        getString(labels[value]),
                        view -> {
                            CharSequence[] items = new CharSequence[values.length];
                            int checked = 0;
                            for (int i = 0; i < values.length; i++) {
                                items[i] = getString(labels[values[i]]);
                                if (values[i] == selected[0]) checked = i;
                            }
                            new AlertDialog.Builder(this)
                                    .setTitle(title)
                                    .setSingleChoiceItems(
                                            items,
                                            checked,
                                            (dialog, which) -> {
                                                selected[0] = values[which];
                                                current[0].setText(items[which]);
                                                prefs.edit()
                                                        .putInt(setting.key(), values[which])
                                                        .apply();
                                                notifySettingsChanged();
                                                dialog.dismiss();
                                            })
                                    .setNegativeButton(android.R.string.cancel, null)
                                    .show();
                        });
    }

    private void toggle(LinearLayout parent, String title, Options.Flag setting, boolean value) {
        Switch toggle = new Switch(this);
        toggle.setText(title);
        toggle.setTextSize(15);
        toggle.setTextColor(Widgets.PRIMARY);
        toggle.setMinHeight(ui.dp(48));
        toggle.setSwitchPadding(ui.dp(14));
        toggle.setChecked(value);
        ui.add(parent, toggle, 3);
        toggle.setOnCheckedChangeListener((view, checked) -> {
            prefs.edit().putBoolean(setting.key(), checked).apply();
            notifySettingsChanged();
        });
    }

    /** {@code format} is a string resource with one {@code %d} for the value. */
    private void slider(
            LinearLayout parent, String title, Options.Range setting, int initial, int format) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = ui.text(title, 15, Widgets.PRIMARY);
        row.addView(
                label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView readout = ui.text(getString(format, initial), 15, Widgets.ACCENT);
        readout.setTypeface(Typeface.MONOSPACE);
        row.addView(readout);
        ui.add(parent, row, 14);

        SeekBar bar = new SeekBar(this);
        bar.setId(View.generateViewId());
        bar.setContentDescription(title);
        bar.setMin(setting.min());
        bar.setMax(setting.max());
        bar.setKeyProgressIncrement(1);
        bar.setProgress(initial);
        bar.setMinimumHeight(ui.dp(48));
        label.setLabelFor(bar.getId());
        readout.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        parent.addView(
                bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(48)));
        bar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        readout.setText(getString(format, progress));
                        if (!fromUser) return;
                        pendingSliders.put(setting.key(), progress);
                        refreshPreviews();
                        main.removeCallbacks(saveSliders);
                        // This also saves changes made by keyboard or accessibility services.
                        main.postDelayed(saveSliders, 180);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                        flushSliders();
                    }
                });
    }

    private void flushSliders() {
        main.removeCallbacks(saveSliders);
        if (pendingSliders.isEmpty()) return;
        SharedPreferences.Editor editor = prefs.edit();
        for (Map.Entry<String, Integer> change : pendingSliders.entrySet()) {
            editor.putInt(change.getKey(), change.getValue());
        }
        pendingSliders.clear();
        editor.apply();
        notifySettingsChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (status != null) status.start();
        pulsePreview.start();
    }

    @Override
    protected void onPause() {
        if (status != null) status.stop();
        pulsePreview.stop();
        flushSliders();
        super.onPause();
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            return getString(R.string.unknown_version);
        }
    }

    private void notifySettingsChanged() {
        getContentResolver().notifyChange(ConfigProvider.URI, null);
        refreshPreviews();
    }

    /** The saved settings plus the slider being moved. */
    private Options currentOptions() {
        Map<String, Object> values = new HashMap<>(prefs.getAll());
        values.putAll(pendingSliders);
        return new Options(values);
    }

    private void refreshPreviews() {
        Options options = currentOptions();
        artworkPreview.setBlur(options.blur);
        artworkPreview.setDim(options.dim);
        pulsePreview.configure(options);
    }

    private void askToRestore() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.restore_look)
                .setMessage(R.string.restore_look_question)
                .setPositiveButton(
                        R.string.restore,
                        (dialog, which) -> {
                            main.removeCallbacks(saveSliders);
                            pendingSliders.clear();
                            SharedPreferences.Editor editor = prefs.edit();
                            for (String key : Options.LOOK) editor.remove(key);
                            editor.apply();
                            notifySettingsChanged();
                            recreate();
                        })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
