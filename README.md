# Glyph Toy — Wattage Indicator

An open-source Android app and Glyph Toy service designed for Nothing smartphones with the **Glyph Matrix** display (such as the Nothing Phone (4a) Pro and Phone (3)). 

**Wattage Indicator** displays your phone's real-time charging wattage (e.g., `45W`) on the rear Glyph Matrix LED display whenever your device is plugged in and charging.

---

## Features

- **Real-Time Charging Wattage:** Automatically calculates and displays live charging power in Watts ($P = V \times I$) using `BatteryManager` current and voltage measurements.
- **Automatic Lifecycle:** Listens for `ACTION_POWER_CONNECTED` and `ACTION_POWER_DISCONNECTED` events to start and stop updates cleanly.
- **Always-On Display (AOD) Support:** Integrates with Nothing OS Glyph Toy Service specifications (`EVENT_AOD`) for low-power periodic updates.
- **Interactive Matrix Simulator:** Includes a companion Android `MainActivity` with a 13x13 LED grid simulator so you can preview matrix rendering directly on screen (tap simulator card to test random wattage values from 5W to 65W).
- **Settings Integration:** Includes a shortcut to launch the native Nothing OS **Toys Manager** (`com.nothing.thirdparty.matrix.toys.manager.ToysManagerActivity`) or system settings.

---

## Device & System Requirements

| Requirement | Details |
| :--- | :--- |
| **Verified Target Hardware** | Nothing Phone (4a) Pro (`Glyph.DEVICE_25111p`, 13x13 Glyph Matrix) |
| **SDK-Supported Hardware** | Nothing Phone (3) (`Glyph.DEVICE_23112`, 25x25 Glyph Matrix) |
| **Minimum OS Version** | Android 14 (API 34) |
| **Target OS Version** | Android 15 (API 35) |
| **Required Permissions** | `com.nothing.ketchum.permission.ENABLE` |

> **Note on Verification:** Build and unit tests are verified via Gradle. Physical LED rendering must be tested on compatible Nothing hardware with Glyph Matrix support.

---

## Project Structure

```
glyphtoy/
├── app/
│   ├── libs/
│   │   └── GlyphMatrix-Developer-Kit-main/  # Nothing Glyph Matrix Developer Kit SDK & docs
│   └── src/
│       ├── main/
│       │   ├── java/tech/nothing/glyph/wattageindicator/
│       │   │   ├── MainActivity.kt           # Simulator & settings launcher
│       │   │   └── WattageGlyphService.kt    # Glyph Toy service implementation
│       │   └── AndroidManifest.xml
│       └── test/
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE                                    # MIT License file
└── gradle/
```

---

## How to Build and Run

### Prerequisites
- [Android Studio Ladybug (2024.2.1+)](https://developer.android.com/studio) or IntelliJ IDEA with Android plugin.
- JDK 17.
- Android SDK Platform 35.

### Building from Command Line
1. **Clone the repository:**
   ```bash
   git clone https://github.com/ankit-thakur07/glyphtoy.git
   cd glyphtoy
   ```

2. **Build the Debug APK:**
   ```bash
   ./gradlew assembleDebug
   ```

3. **Run Unit Tests:**
   ```bash
   ./gradlew testDebugUnitTest
   ```

4. **Install on Connected Device:**
   ```bash
   ./gradlew installDebug
   ```

---

## How to Activate as a Glyph Toy

1. Install the APK on a supported Nothing smartphone.
2. Open the app and tap **Open Glyph Toys Settings** (or navigate to **Settings > Glyph Interface > Glyph Toys** on your device).
3. Select and enable **Wattage Indicator** in the Glyph Toys list.

---

## Third-Party Code & Attribution

- **Nothing Glyph Matrix Developer Kit SDK** (`glyph-matrix-sdk-2.0.aar`), Copyright © Nothing Technology Limited. Provided under the [Glyph SDK End User License Agreement](app/libs/GlyphMatrix-Developer-Kit-main/LICENSE.md).
- **AndroidX & Material Components**, Copyright © Android Open Source Project, licensed under the [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0).

---

## Contributing

Contributions, bug reports, and feature requests are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) for details on how to get started.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/my-new-feature`)
3. Commit your changes (`git commit -am 'Add some feature'`)
4. Push to the branch (`git push origin feature/my-new-feature`)
5. Create a new Pull Request

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
