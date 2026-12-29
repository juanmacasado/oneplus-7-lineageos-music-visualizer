# Recovery

If only an effect misbehaves, open the settings app and use **Disable both effects**. For a SystemUI problem, disable **YAAP Music Visualizer** in the Xposed manager. If an existing process still has the module loaded, follow the framework's instructions to reload SystemUI or restart normally.

## If SystemUI keeps restarting

The module counts SystemUI starts that last less than a minute. After three in a row, it stays paused at the next start and installs no hooks, whether or not it was the cause. The app then shows **Paused for safety**. To run the module again, tap **Try again** and reload SystemUI. Installing another version of the module or an OTA also ends the pause.

The count is in `/data/user_de/0/com.android.systemui/files/yaap-music-visualizer.startup`, a small file that stays after uninstalling the module and can be deleted. Reloading SystemUI by hand several times within a few minutes also triggers the pause.

## Disabling the module over ADB

On a device with ADB and root access already configured, Vector 2.2 can disable this module by package ID:

```bash
adb shell "su -c '/data/adb/modules/zygisk_vector/cli modules disable io.github.juanmacasado.musicvisualizer'"
```

Releases up to 0.3.0-alpha.2 use the package ID `dev.yaap.musicenhancer` instead.

Confirm that the manager lists the module as disabled before reloading it or restarting the device. For other framework versions, use their documented recovery method. Recovery should target the individual module and keep the ROM and user data intact.
