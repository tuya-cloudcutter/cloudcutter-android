# Cloudcutter Android

Android app providing [tuya-cloudcutter](https://github.com/tuya-cloudcutter/tuya-cloudcutter) functionality.

This project is work-in-progress, and currently more of a PoC than an actual, working product.

Current state of the app:

- Lightleak profiles are fully supported - they detach the device from the Tuya cloud and then dump its flash contents.
- Classic profiles can't run in this app. They only detach the device from the Tuya cloud, and finishing after that needs the host to impersonate the Tuya cloud over TLS-PSK, which Android doesn't support. They also can't dump the flash. They are hidden by default; turn them on in Settings to see which desktop tool to use instead.
- Brute force mode tries the selected Lightleak profiles from top to bottom until one of them works, for when you don't know which firmware the device runs.

The app also needs a dummy Wi-Fi access point (`CustomAP device`) to talk to the target. Its firmware isn't part of this repository: flash it from the [`platformio-custom-ap`](https://github.com/tuya-cloudcutter/lightleak/tree/master/platformio-custom-ap) project onto an ESP32, ESP32-C3, ESP8266, or a BK7231/RTL8710B board with LibreTiny. The [Lightleak README](https://github.com/tuya-cloudcutter/lightleak/blob/master/README.md) describes how to build and upload it. A correctly flashed device broadcasts a `LightleakIdle` network - don't connect to it manually, the app does that itself.

How to use it:
- Download the .APK from [Releases](https://github.com/tuya-cloudcutter/cloudcutter-android/releases) and install it.
- Before running the process, ensure you have both Wi-Fi and Location enabled (otherwise it'll just fail silently, waiting forever and timing out).
- Grant the Location permission (and Nearby devices on Android 13 and newer) when the app asks for it. It's required for Wi-Fi scanning and connecting. If you deny it permanently, use the "Open settings" button in the dialog.
- Don't know which profile matches your device? Open Brute force from the profile list, select the profiles to try, choose the starting device state and an output directory, and the app will try them one by one until one succeeds.
- Classic profiles are hidden by default. Turn them on in Settings (gear icon in the toolbar) if you want to see them; tapping one explains that the app can't run it and recommends the desktop [tuya-cloudcutter](https://github.com/tuya-cloudcutter/tuya-cloudcutter) or [lightleak](https://github.com/tuya-cloudcutter/lightleak) tools instead.
- Refer to the [Lightleak README](https://github.com/tuya-cloudcutter/lightleak/blob/master/README.md) for a usage guide.
