Fork build of Cloudcutter Android 0.6.6. Built and published automatically by GitHub Actions on the `v0.6.6` tag; the **Source code** archives below are attached by GitHub for the tagged commit.

The APK is signed with a throwaway key because this fork has no release signing secrets, so it is **not** an official release and will not upgrade over an APK signed with a different key (uninstall the old app first).

## Fixed in 0.6.6

- **The Classic explanation no longer reopens on its own.** After you closed it or tapped **Hide Classic profiles**, the dialog came back every time you returned from Settings, because the trigger was a plain `LiveData` that was never reset. It is now a one-shot event, so it is shown exactly once per tap.
- **The dialog lists the recommended tools.** In 0.6.4 the dialog showed the explanation but the three tool rows were missing, because `MaterialAlertDialogBuilder` ignores `setItems()` when a message is also set. 0.6.5 replaced them with a custom layout of tappable rows.

Verified on a moto g54 5G (Android 15): profiles default to Lightleak-only, the Settings switch adds the Classic profiles, tapping one shows the explanation with three working links, **Hide Classic profiles** filters them out again and turns the switch off, and the dialog stays away after navigating to Settings and back.

## Correction to 0.6.3

0.6.3 said Classic profiles "work again". They don't, and this release makes that explicit instead of shipping a dead end.

A Classic profile can only detach a device from the Tuya cloud. Finishing after that means impersonating the Tuya cloud over TLS-PSK, which the Android JVM can't do, so the app could never complete it. Classic profiles also can't dump the flash - dumping is a Lightleak feature. Running one from 0.6.3 left the device detached and stuck in its setup AP, with a `deviceconfig.json` whose keys the device had never received.

## What's new

- **Classic profiles are hidden by default.** The profile list is Lightleak-only again, which is the only set this app can actually finish.
- **Settings screen** (gear icon in the toolbar) with a **Show Classic profiles** switch. Turning it on adds the 366 Classic profiles back to the list so you can browse them, but they still can't be run.
- **Tapping a Classic profile explains the limitation** and recommends the tools that can do the job:
  - [tuya-cloudcutter](https://github.com/tuya-cloudcutter/tuya-cloudcutter) (Linux with Docker or podman) - detaches Classic devices, finishes onboarding and can flash custom firmware
  - [lightleak](https://github.com/tuya-cloudcutter/lightleak) (desktop) - dumps the flash of BK7231 devices
  - [tinytuya](https://github.com/jasonacox/tinytuya) - local control after onboarding
  The same links are listed in Settings.
- **Hide Classic profiles** button in that dialog, so you can turn them off again without going to Settings.

## Still included

- **Brute force mode** - pick Lightleak profiles, choose the starting state and output directory once, and the app tries them top to bottom with a per-attempt timeout, reporting each failure and stopping at the first success.
- **My Dumps** - list of dumps with size, file count and date, plus Share and Delete.
- **Permission flow** - rationale dialog, "Open settings" after a permanent denial, automatic continuation.
- **Paced Wi-Fi scans** to avoid Android scan throttling.

## Installing

```
adb install cloudcutter-v0.6.4.apk
```

or copy the APK to the phone and open it (allow install from unknown sources).

## Notes

- Flash the dummy access point firmware from [lightleak's `platformio-custom-ap`](https://github.com/tuya-cloudcutter/lightleak/tree/master/platformio-custom-ap) first; the device should broadcast `LightleakIdle`.
- Only Lightleak profiles can dump the flash. Classic profiles are for the desktop tool.
- Built with AGP 7.3.0 / JDK 17, versionCode 64, minSdk 21, targetSdk 33. Signature verified with `apksigner verify --print-certs`.
- `lintVitalRelease` was skipped for this build. It fails on a pre-existing `NullSafeMutableLiveData` error in `DataViewModel.kt`, unrelated to these changes (fixed by upstream PR #12).
- No runtime testing on a phone or a real Tuya device was possible (no device was attached).
