# Cloudcutter Android

Android app providing [tuya-cloudcutter](https://github.com/tuya-cloudcutter/tuya-cloudcutter) functionality.

This project is work-in-progress, and currently more of a PoC than an actual, working product.

Current state of the app:

- Only Lightleak profiles may be used, "Classic" profiles are not implemented yet.
- If it happens to work at all, the only available functionality is dumping flash contents.

The app also needs a dummy Wi-Fi access point (`CustomAP device`) to talk to the target. Its firmware isn't part of this repository: flash it from the [`platformio-custom-ap`](https://github.com/tuya-cloudcutter/lightleak/tree/master/platformio-custom-ap) project onto an ESP32, ESP32-C3, ESP8266, or a BK7231/RTL8710B board with LibreTiny. The [Lightleak README](https://github.com/tuya-cloudcutter/lightleak/blob/master/README.md) describes how to build and upload it. A correctly flashed device broadcasts a `LightleakIdle` network - don't connect to it manually, the app does that itself.

How to use it:
- Download the .APK from [Releases](https://github.com/tuya-cloudcutter/cloudcutter-android/releases) and install it.
- Before running the process, ensure you have both Wi-Fi and Location enabled (otherwise it'll just fail silently, waiting forever and timing out).
- Grant the Location permission (and Nearby devices on Android 13 and newer) when the app asks for it. It's required for Wi-Fi scanning and connecting. If you deny it permanently, use the "Open settings" button in the dialog.
- Refer to the [Lightleak README](https://github.com/tuya-cloudcutter/lightleak/blob/master/README.md) for a usage guide.
