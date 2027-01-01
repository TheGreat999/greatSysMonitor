# greatSysMonitor

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-33-blue)
![Root](https://img.shields.io/badge/root-not%20needed-brightgreen)

A home-screen widget that shows avialable RAM, available storage, battery wattage, CPU load and uptime. No root needed.

<img src="docs/screenshot.png" alt="The widget showing free RAM and storage with bars, battery wattage, CPU load and uptime" width="450">

## Features

- **RAM and storage**: free and total, each with a bar that shows the free share.
- **Battery wattage**: `+` while charging, `−` while draining.
- **CPU load**: 1, 5 and 15 minute load averages, plus uptime.
- **Live**: refreshes every 5 seconds while the screen is on and stops when it is off.
- **No notification**: the app never asks for notification permission, so Android keeps its service notification hidden.
- **Matches your phone**: uses the system's Material You colours, in light and dark mode.
- **Small**: plain Kotlin with no libraries. It has no internet permission.

## How it works

| Value | Source |
| ----- | ------ |
| RAM | `ActivityManager.MemoryInfo` |
| Storage | `StatFs` on the data partition |
| Wattage | `BatteryManager` current × battery voltage |
| Load | `/system/bin/uptime`, because Android blocks apps from reading `/proc/loadavg` |
| Uptime | `SystemClock.elapsedRealtime()` |

- Android limits normal widget updates to one every 30 minutes, so a foreground service does the 5 second refresh.
- Android only lets that service start while the app is in the foreground. An invisible activity runs for a moment when you add the widget, just to start it.

## Good to know

- Wattage is the power going into or out of the **battery**. It is not charger output or CPU power. With charging paused or bypassed it can be near zero or negative while plugged in.
- The widget expects battery current in µA, as Android specifies. Some phones report mA, which makes the wattage read near zero.
- Storage is the data partition, so the total is smaller than the advertised size. Sizes use 1 GB = 1024³ bytes.
- Android may list the app under "active apps" in Quick Settings. If you stop it there, tap the widget to start it again.

## Requirements

- Any phone with Android 13 (API 33) or later and a launcher that supports widgets
- Tested on: Motorola Edge 70 Fusion (Android 17)
- create a pull request or contact me to add your device to this list if you tested on it

## Building

### Prerequisites

- JDK 17 or later
- Android SDK with platform 37
- Gradle 9.x (the project has no Gradle wrapper)

### Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/TheGreat999/greatSysMonitor.git
   cd greatSysMonitor
   ```

2. Create a `local.properties` file that points to your Android SDK:

   ```properties
   sdk.dir=/path/to/android-sdk
   ```

3. Run the tests and build the debug APK:

   ```bash
   gradle :app:testDebugUnitTest :app:assembleDebug
   ```

   The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Installation

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Then long-press the home screen, open **Widgets**, and add **greatSysMonitor**.

### Widget stacks

Some launchers only let you stack a widget when its default size matches the stack. This widget is 5x2 by default, so if it isn't offered, resize the stack to 5x2 first.

To use another default size, change `targetCellWidth` and `targetCellHeight` in `app/src/main/res/xml/widget_info.xml`.

## Project structure

```
greatSysMonitor/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── kotlin/dev/thegreat/greatsys/
│       │   │   ├── Stats.kt              # Reads and formats the values
│       │   │   ├── MonitorWidget.kt      # Widget provider: draws the widget
│       │   │   ├── MonitorService.kt     # 5 second refresh while the screen is on
│       │   │   └── StartActivity.kt      # Invisible, starts the service on placement
│       │   └── res/                      # Layout, colours, widget settings
│       └── test/                         # Unit tests for parsing and formatting
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Contributing

This is a one-off vibe coded project, if you would like to add more feature please create an pull request but don't expect it will be merged.
You can always fork it.

## License

Copyright (C) 2027 [TheGreat999](https://github.com/TheGreat999)

Released under the [GNU Lesser General Public License v2.1 or later](LICENSE) (`LGPL-2.1-or-later`).

You are free to use, study, share and modify this software, including in commercial work. If you distribute a modified version of greatSysMonitor itself, you must release those changes under the same license and keep the copyright notice, so credit stays with the original author.

## Disclaimer

This is a full AI generated project.
