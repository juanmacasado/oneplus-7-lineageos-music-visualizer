// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.config;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import io.github.juanmacasado.musicvisualizer.R;
import io.github.juanmacasado.musicvisualizer.core.Players;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;

/**
 * Lists the installed apps that offer media playback, found through the media services and media
 * button receivers declared in {@code <queries>}. It needs no permission and sees no other app.
 */
final class PlayerPicker {
    private static final String[] SERVICES = {
        "android.media.browse.MediaBrowserService",
        "androidx.media3.session.MediaLibraryService",
        "androidx.media3.session.MediaSessionService"
    };

    private record App(String name, String label) {}

    private PlayerPicker() {}

    static String summary(Context context, Players players) {
        if (players.all()) return context.getString(R.string.players_all);
        List<String> labels = new ArrayList<>();
        for (String name : players.packages()) labels.add(label(context, name));
        labels.sort(String.CASE_INSENSITIVE_ORDER);
        return String.join(", ", labels);
    }

    static void show(Context context, Players current, Consumer<Players> onPicked) {
        List<App> apps = installed(context, current);
        Set<String> chosen = new TreeSet<>(current.packages());
        CharSequence[] labels = new CharSequence[apps.size()];
        boolean[] checked = new boolean[apps.size()];
        for (int i = 0; i < apps.size(); i++) {
            labels[i] = apps.get(i).label;
            checked[i] = chosen.contains(apps.get(i).name);
        }
        new AlertDialog.Builder(context)
                .setTitle(R.string.players)
                .setMultiChoiceItems(
                        labels,
                        checked,
                        (dialog, which, on) -> {
                            if (on) chosen.add(apps.get(which).name);
                            else chosen.remove(apps.get(which).name);
                        })
                .setPositiveButton(
                        android.R.string.ok, (d, which) -> onPicked.accept(Players.of(chosen)))
                .setNeutralButton(R.string.players_all, (d, which) -> onPicked.accept(Players.ALL))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** Chosen players stay listed even if they were uninstalled, so they can be removed. */
    private static List<App> installed(Context context, Players current) {
        PackageManager packages = context.getPackageManager();
        Set<String> names = new TreeSet<>(current.packages());
        for (String action : SERVICES)
            for (ResolveInfo info : packages.queryIntentServices(new Intent(action), 0))
                addApp(packages, names, info.serviceInfo.packageName);
        Intent button = new Intent(Intent.ACTION_MEDIA_BUTTON);
        for (ResolveInfo info : packages.queryBroadcastReceivers(button, 0))
            addApp(packages, names, info.activityInfo.packageName);
        List<App> apps = new ArrayList<>();
        for (String name : names) apps.add(new App(name, label(context, name)));
        apps.sort((a, b) -> a.label.compareToIgnoreCase(b.label));
        return apps;
    }

    /** System services without an icon, such as Bluetooth, are not players. */
    private static void addApp(PackageManager packages, Set<String> names, String name) {
        if (packages.getLaunchIntentForPackage(name) != null) names.add(name);
    }

    private static String label(Context context, String name) {
        PackageManager packages = context.getPackageManager();
        try {
            return packages.getApplicationLabel(packages.getApplicationInfo(name, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return name;
        }
    }
}
