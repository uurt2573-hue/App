# Lookout - Android BLE Scanner

Android port of the Lookout BLE scanner that detects Axon/Taser law enforcement equipment via Bluetooth Low Energy (BLE).

Inspired by talks at DEF CON 31 by Null Agent and Sally.

## Features

- Scans for BLE devices with OUI `00:25:DF` (Axon/Taser International Inc)
- Plays alert sound when devices are detected
- Logs detected devices to `cops.log` file
- Real-time UI updates showing detected devices and timestamps
- 12-second scan intervals (configurable)
- Background scanning service

## Requirements

- Android 5.0+ (API 21+)
- Bluetooth 4.0+ (BLE support)
- Location permissions (required for BLE scanning on Android)

## Permissions

The app requires the following permissions:
- `BLUETOOTH`
- `BLUETOOTH_ADMIN` / `BLUETOOTH_SCAN` (Android 12+)
- `ACCESS_FINE_LOCATION`
- `ACCESS_COARSE_LOCATION`

Permissions are requested at runtime on Android 6.0+.

## Installation

1. Clone the repository
2. Open in Android Studio
3. Build and run on your device or emulator

## Configuration

To detect a different organization's BLE devices, modify the `TARGET_OUI` in `BLEScannerService.kt`:

```kotlin
private val TARGET_OUI = "0025DF" // Change to your target OUI
```

To change the scan interval, modify `SCAN_INTERVAL_MS`:

```kotlin
companion object {
    const val SCAN_INTERVAL_MS = 12000L // 12 seconds
}
```

## Files

- `AndroidManifest.xml` - App manifest with permissions and components
- `MainActivity.kt` - Main UI activity
- `BLEScannerService.kt` - Background BLE scanning service
- `activity_main.xml` - Main activity layout
- `build.gradle` - Gradle build configuration
- `strings.xml` - String resources

## Logs

Detected devices are logged to:
```
/Android/data/com.example.bledetector/files/logs/cops.log
```

View logs via Android Studio's Logcat or pull the file using:
```bash
adb pull /sdcard/Android/data/com.example.bledetector/files/logs/cops.log
```

## License

See LICENSE file for details.
