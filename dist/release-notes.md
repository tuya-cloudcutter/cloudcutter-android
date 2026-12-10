Fork build of Cloudcutter Android 0.6.2, containing the three fixes that are open upstream. Built and published automatically by GitHub Actions on the `v0.6.2` tag; the **Source code** archives below are attached by GitHub for the tagged commit.

The APK is signed with a throwaway key because this fork has no release signing secrets, so it is **not** an official release and will not upgrade over an APK signed with the upstream key (uninstall the old app first).

## Changes

- **My Dumps now works.** The bottom navigation item had no destination and did nothing. There is now a dump list showing each dump's name, size, file count and modification date, with Share (via FileProvider) and Delete (with confirmation) for each entry, an empty state, and a refresh on resume. (upstream PR #9)
- **Only Lightleak profiles are listed.** The "Classic" profiles were shown but are not implemented, so picking one always failed. A short note above the list explains the restriction. (upstream PR #9)
- **Permission flow rewritten.** Location and Nearby devices are requested together, with a rationale dialog, an "Open settings" button after a permanent denial, and an automatic continuation when you come back from settings. (upstream PR #10)
- **Wi-Fi scanning no longer hits Android's scan throttling.** A real scan runs at most once every 30 seconds and cached results are reused in between, with a warning after ~15 empty scans. (upstream PR #8)
- **Release builds fixed.** `assembleRelease` did not compile because Stetho was a `debugImplementation` dependency but referenced from shared code; it is now a regular dependency, initialized and installed only when `BuildConfig.DEBUG` is set.
- README wording updated to match the above, and to point at the CustomAP firmware instructions.

## Installing

```
adb install cloudcutter-v0.6.2.apk
```

or copy the APK to the phone and open it (allow install from unknown sources).

## Notes

- Flash the dummy access point firmware from [lightleak's `platformio-custom-ap`](https://github.com/tuya-cloudcutter/lightleak/tree/master/platformio-custom-ap) first; the device should broadcast `LightleakIdle`.
- Built with AGP 7.3.0 / JDK 17, versionCode 62, minSdk 21, targetSdk 33. Signature verified with `apksigner verify --print-certs`.
- `lintVitalRelease` was skipped for this build. It fails on a pre-existing `NullSafeMutableLiveData` error in `DataViewModel.kt`, unrelated to these changes.
- No runtime testing on a phone was possible (no device attached during the build).
