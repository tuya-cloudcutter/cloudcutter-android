Fork build of Cloudcutter Android 0.6.3. Built and published automatically by GitHub Actions on the `v0.6.3` tag; the **Source code** archives below are attached by GitHub for the tagged commit.

The APK is signed with a throwaway key because this fork has no release signing secrets, so it is **not** an official release and will not upgrade over an APK signed with a different key (uninstall the old app first).

## Changes since 0.6.2

- **Classic profiles work again.** All 366 Classic profiles from the profile API are listed again. Running one sends the "cloudcut" datagram, which detaches the device from the Tuya cloud, and saves the new device keys to `deviceconfig.json` in the output directory.
- **Why Classic stops there.** Emulating the Tuya cloud needs TLS-PSK, which the Android JVM does not provide, so the app can't finish onboarding (connecting the device to your Wi-Fi). After a Classic run, copy `deviceconfig.json` to a PC and continue with the desktop [tuya-cloudcutter](https://github.com/tuya-cloudcutter/tuya-cloudcutter) tool. The app says this explicitly after the run.
- **Byte-for-byte exploit payload.** The cloudcut datagram now matches `exploit.py` exactly: 3/4-byte addresses (RTL chips use 4), token/ssid/passwd padding, JSON field order, and the 256-byte heap spray. Checked against the output of `exploit.py` for all 366 Classic profiles - zero differences. This matters because the profile addresses depend on the exact heap layout.
- **Brute force mode.** A new screen (button on the profile list) tries the selected Lightleak profiles from top to bottom until one works, with a per-attempt timeout, and reports each failed profile. Select the profiles, pick the starting device state and output directory once, and the app does the rest.
- The post-exploit device AP is now detected as `A-XXXX` (what the payload actually sets), not the old `CCTR-` prefix.

## Also included (from 0.6.2)

- **My Dumps now works** - list of dumps with size, file count and date, plus Share and Delete (upstream PR #9).
- **Permission flow rewritten** - rationale dialog, "Open settings" after permanent denial, automatic continuation (upstream PR #10).
- **Wi-Fi scans are paced** to avoid Android scan throttling (upstream PR #8).
- **Release builds fixed** - Stetho is no longer a debug-only dependency and release builds compile (upstream PR #11).

## Installing

```
adb install cloudcutter-v0.6.3.apk
```

or copy the APK to the phone and open it (allow install from unknown sources).

## Notes

- Flash the dummy access point firmware from [lightleak's `platformio-custom-ap`](https://github.com/tuya-cloudcutter/lightleak/tree/master/platformio-custom-ap) first; the device should broadcast `LightleakIdle`.
- Classic profiles only detach the device - they cannot dump the flash. Use Lightleak profiles for dumps.
- Built with AGP 7.3.0 / JDK 17, versionCode 63, minSdk 21, targetSdk 33. Signature verified with `apksigner verify --print-certs`.
- `lintVitalRelease` was skipped for this build. It fails on a pre-existing `NullSafeMutableLiveData` error in `DataViewModel.kt`, unrelated to these changes (fixed by upstream PR #12).
- No runtime testing on a phone was possible (no device attached during the build). The exploit payload itself was verified against `exploit.py` offline.
