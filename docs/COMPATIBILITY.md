# Compatibility and OTA checks

| Branch | Minimum evidence | What is still unknown |
| --- | --- | --- |
| Infinity-X 4.3 (Android 17) | All 48 members of the contract found in the SystemUI APK of the 2026-12-22 build. Artwork, Pulse on the speaker with OpenTubeX, PIN, fingerprint and face unlock checked on the device on 2026-12-30. | Other routes, transitions and daily use |
| LineageOS [22.2](https://github.com/LineageOS/android_frameworks_base/tree/lineage-22.2), [23.2](https://github.com/LineageOS/android_frameworks_base/tree/lineage-23.2) and [24.0](https://github.com/LineageOS/android_frameworks_base/tree/lineage-24.0) (Android 15, 16 and 17) | Every member that the contract requires on each version, and the layer order, found in the source on 2026-12-30 | Device APK verification and runtime behavior |

LineageOS and Infinity-X report the fingerprint of the stock system, so the bootstrapping code checks `ro.build.flavor` instead, such as `lineage_guacamoleb-userdebug` or `infinity_guacamoleb-user`, rather than a dated build ID. It verifies required class, field and method signatures before it installs hooks. Known Android 15 and 16 differences are conditional. Required safety signals remain mandatory. The hook installer can use either verified shade attachment method and selects the full UDFPS handlers by signature. Missing optional media-art fields only affect that artwork source. The app never rewrites SystemUI or intercepts input for its overlay.

## Checking an OTA

Obtain `SystemUI.apk` locally from the build you want to check. On an already connected device, `adb shell pm path com.android.systemui` prints its path and `adb shell getprop ro.build.version.sdk` prints its SDK. Pull the APK from that path with `adb pull` or use a copy extracted from the OTA. Keep the APK local.

```bash
python3 scripts/check-reference.py /path/to/SystemUI.apk --sdk 37
```

Use SDK 35 for Android 15 and 36 for Android 16. The checker reads class definitions from DEX and compares them with `scripts/systemui-contract.json`, the same contract the module verifies at startup. It reports missing required and optional members. A static pass is a prerequisite for further testing. It cannot establish ART hook execution, view composition, biometric behavior or audio capture. After an OTA, open Vector and keep both effects off for the first runtime check.

## Runtime checklist

| Test | Expected behavior |
| --- | --- |
| Module status | **Active** with the module loaded, **Not loaded** after disabling it and reloading SystemUI, and **Update not loaded yet** after installing another version without reloading. |
| Load with both effects off | No overlay or FFT capture. Normal sleep, wake, PIN and fingerprint. |
| Artwork only | Artwork shows while playing, leaves the original background on pause and returns on resume. |
| Transitions | Artwork and Pulse fade in, fade out on pause and blend between songs. The fingerprint, PIN and unlocking hide them at once. |
| Track change and no artwork | Show the current track's cover when available. Leave the original background for a track without a readable cover. |
| PIN, fingerprint press, AOD, quick settings and unlock | Effects are hidden during these states. The fingerprint region is clear when the layer is allowed. |
| Lock screen privacy settings | Hiding notifications or lock screen media hides both effects. With sensitive content hidden, artwork and album colors still show. |
| Resolution change and rotation | Render only with valid, aligned sensor geometry. |
| Pulse only | Bars respond to locally played audio. Silence or unavailable FFT produces no fabricated bars. |
| Bluetooth, USB, Hi-Res or offload | Verify each route separately. The module does not switch audio routing. Only the speaker is verified. |
| Bass vibration | "Only while Pulse is shown" ticks only with Pulse on screen; "Whenever music plays" also ticks with the screen off or unlocked. Turning off media vibration in Android silences both. |
| Both effects | Artwork and FFT work together after the independent checks pass. |
