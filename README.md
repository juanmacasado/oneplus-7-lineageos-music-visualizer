# OnePlus 7 LineageOS Music Visualizer

[![Verify](https://github.com/juanmacasado/oneplus-7-lineageos-music-visualizer/actions/workflows/verify.yml/badge.svg)](https://github.com/juanmacasado/oneplus-7-lineageos-music-visualizer/actions/workflows/verify.yml)
[![Release](https://img.shields.io/github/v/release/juanmacasado/oneplus-7-lineageos-music-visualizer?include_prereleases&sort=semver)](https://github.com/juanmacasado/oneplus-7-lineageos-music-visualizer/releases)
[![License: GPL-3.0-or-later](https://img.shields.io/badge/license-GPL--3.0--or--later-blue.svg)](LICENSE)

Full-screen album artwork and a real FFT audio visualizer on the lock screen of **LineageOS** and **Infinity-X** on the **OnePlus 7 (`guacamoleb`)**, as an Xposed module for SystemUI.

> [!IMPORTANT]
> This project continues in [OnePlus Music Visualizer](https://github.com/juanmacasado/oneplus-music-visualizer), one app for several OnePlus phones and ROMs, including the OnePlus 7. This repository is archived. To move to the new app, uninstall this one, install the new one, enable it for System UI in your Xposed manager and set your options again.

> **Unofficial project.** LineageOS Music Visualizer is independent and is not affiliated with, or endorsed by, LineageOS or Infinity-X. Please report problems here, not to them.

## Features

- **Album artwork** fills the lock screen while music plays, with adjustable blur and dimming previewed live in the settings.
- **Pulse** draws the spectrum of the audio Android is playing in nine styles (solid bars, fading blocks, neon glow, analog meter, minimal wave, sparkles, Matrix, particles and waveform), colored from the album artwork (the color of Android's media player or the most vivid one), the system accent, a cycling lava lamp or a custom color. Bass beats can also tick the vibration motor, following Android's media vibration setting. It reads the output FFT through Android's `Visualizer` and never records the microphone.
- **Safe by default.** Both effects start off and stay off whenever the settings cannot be read. Once enabled, they use a recommended setup (full blur, 280 dp of solid bars at the bottom edge, 15 updates per second, album colors). They only render on the awake lock screen during local playback, hide for PIN entry, fingerprint, quick settings, AOD and unlocking, and keep the fingerprint sensor area clear. If a SystemUI update changes anything the module relies on, it installs no hooks at all. If SystemUI keeps restarting, the module pauses itself.
- **Private.** The app requests no permissions and makes no network connections. Settings stay on the device, excluded from backups. The effects follow Android's lock screen privacy settings: if the lock screen hides notifications or media, both effects stay off.

## Requirements

- OnePlus 7 (`guacamoleb`) with LineageOS based on Android 15, 16 or 17, or Infinity-X based on Android 17.
- Root with Zygisk, and an Xposed framework that supports the legacy Xposed API. Development used Vector 2.2 with NeoZygisk 2.4.

Other ROMs and devices are not supported. The module recognizes these builds without depending on an OTA date, but each OTA's SystemUI still has to match. See [compatibility and OTA checks](docs/COMPATIBILITY.md).

| ROM | Status |
| --- | --- |
| Infinity-X 4.3 (Android 17) | Tested on hardware on the 2026-12-22 build: artwork, Pulse on the speaker, PIN, fingerprint and face unlock work. |
| LineageOS 22.2, 23.2 and 24.0 (Android 15 to 17) | Supported from LineageOS source; not yet verified on hardware. |
| Later versions | Checked at startup; the module disables itself if SystemUI changed. |

Infinity-X has its own lock screen visualizer. Turn it off in the ROM settings, or both are drawn at the same time.

## Installation

1. Download `LineageOS-Music-Visualizer-<version>.apk` from [Releases](https://github.com/juanmacasado/oneplus-7-lineageos-music-visualizer/releases). `SHA256SUMS` next to it has the checksum.
2. Install it and enable the module for **System UI** (`com.android.systemui`) in your Xposed manager. Reload SystemUI or reboot.
3. With both effects still off, check that PIN and fingerprint unlock work. Then enable **Full-screen album artwork** and **Audio visualizer** in the app and play some music; they start with a recommended setup that you can adjust.

## Troubleshooting

- **Artwork does not appear:** artwork depends on what the music app publishes to Android. Check that the lock screen shows notifications and media at all.
- **Pulse shows no bars:** some audio routes may not expose an FFT. Only the speaker is verified on this phone. Silence produces no bars on purpose.
- **Nothing appears at all:** open the app and check **Module status** at the top. It says whether the module is loaded and, if it stopped, why.
- **Something misbehaves:** open the app and tap **Disable both effects**, or disable the module in your Xposed manager. [Recovery](docs/RECOVERY.md) also covers doing it over ADB.
- **Reporting a bug:** tap **Copy diagnostic** in the app and paste it into a [bug report](https://github.com/juanmacasado/oneplus-7-lineageos-music-visualizer/issues/new/choose). If you can, add the short output of `adb logcat -s LineageOSMusicVisualizer`. Neither contains song titles.

## Development

Open the project in Android Studio or run `bash scripts/check-local.sh`. Start with [Building](docs/BUILDING.md), [Architecture](docs/ARCHITECTURE.md) and [Contributing](CONTRIBUTING.md). Changes are listed in the [changelog](CHANGELOG.md), and security issues go through [private reporting](SECURITY.md).

## Related projects

- [OnePlus 12 YAAP Music Visualizer](https://github.com/juanmacasado/oneplus-12-yaap-music-visualizer): the module this one is based on, for the OnePlus 12 with YAAP.
- [OnePlus 7 Wide AMOLED Gamut](https://github.com/juanmacasado/oneplus-7-wide-amoled-gamut): adds the native Wide AMOLED Gamut color profile to LineageOS-based ROMs on the OnePlus 7.

## License

Copyright (C) 2026 LineageOS Music Visualizer contributors. Licensed under the [GNU General Public License v3.0 or later](LICENSE), except the parts that keep the [Apache License 2.0](LICENSES/Apache-2.0.txt). See [NOTICE](NOTICE) for attribution. LineageOS, Infinity-X, YAAP, Android, Vector and Poweramp are separate projects and trademarks of their owners.
