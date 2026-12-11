## Summary

Two user-facing changes on top of the fixes already open upstream:

1. **Brute force mode** - tries selected Lightleak profiles from top to bottom until one of them works.
2. **Classic profiles are no longer presented as runnable.** They are hidden by default; a Settings switch shows them, and tapping one explains that this app can't run it and recommends the desktop tools instead.

> **Stacked on #8, #9, #10, #11.** Those PRs are unmerged, so this diff currently contains their changes too. I'll rebase onto `master` once they land. Reviewing/merging them first makes this diff small.

## Why Classic can't run in this app

A Classic profile only sends the cloudcut datagram, which detaches the device from the Tuya cloud. Everything after that is the fake cloud: the host has to become the `cloudcutterflash` AP and impersonate Tuya over TLS-PSK (`PSK-AES128-CBC-SHA256`), serve the endpoint schemas and run MQTT to hand the device its `localKey`/`secKey` and Wi-Fi credentials. The Android JVM has no matching cipher suite (Conscrypt only provides `TLS_PSK_WITH_AES_128_CBC_SHA`), and the fake-cloud stack isn't part of this app.

Classic also can't dump the flash on any platform - dumping is a Lightleak feature. So a phone-only Classic run left the device detached and stuck in its setup AP, with a `deviceconfig.json` full of keys the device had never received. That was shipped in 0.6.3 and is corrected here.

### What the UI does now

- `SettingsRepository` stores a `showClassicProfiles` flag (default `false`).
- The profile list filters out Classic profiles unless the flag is on.
- Tapping a Classic profile shows a dialog that explains the limitation and links to:
  - [tuya-cloudcutter](https://github.com/tuya-cloudcutter/tuya-cloudcutter) - detach, onboard and flash custom firmware on Linux
  - [lightleak](https://github.com/tuya-cloudcutter/lightleak) - dump the flash of BK7231 devices
  - [tinytuya](https://github.com/jasonacox/tinytuya) - local control after onboarding
- The dialog can turn Classic profiles off again, and a toolbar gear opens a Settings screen with the same switch and links.

The Classic run path itself is still in the branch (the byte-exact `CloudcutPacket`, `buildClassic`, `deviceconfig.json` writer). It is unreachable from the UI. I'm keeping it in this draft because it is verified and useful for a future desktop-parity effort, but I'm happy to drop it from the PR if you'd rather not carry unreachable code - say the word.

## Brute force

A "Brute force" button on the profile list opens a selection screen (checkbox list, All/None). Only Lightleak profiles are listed, because only they can dump the flash. The starting device state and the output directory are chosen once, then the exploit screen runs the selected profiles in list order:

- per-attempt timeout so one incompatible profile can't block the sweep
- each failed profile is reported, and the run stops at the first success
- the state list is refreshed between attempts (`prepare()` clears it)

`menu_exploit` gained three nullable nav args (`bruteForceSlugs`, `bruteForceState`, `storageDir`); single-profile runs behave as before.

## Testing

- `assembleDebug` and `assembleRelease` pass with JDK 17.
- The Classic payload was checked against the real `exploit.py` output for all 366 Classic profiles: 0 differences.
- `lintVitalRelease` still fails on the pre-existing `NullSafeMutableLiveData` error (fixed by #12), so release CI skips it.
- **No runtime test on a phone or a real Tuya device** - no device was attached. The new Settings/dialog flow has only been compiled, not exercised on a device.
