# Network Mode Pro — مدير أوضاع الشبكة

Native Android application in Kotlin. Application ID: `com.mhdy.networkmodepro`.

- Ten shortcuts for common 2G/3G/4G/5G preferred-network choices.
- SIM selection when Android exposes active subscriptions.
- Device, SIM, carrier, data-network type and signal-level information.
- Permission and compatibility status.
- Minimum Android 8.0 (API 26); no root.

**Platform limitation:** ordinary third-party apps cannot silently force preferred network mode on all Android devices. This app opens available system/manufacturer settings and does not claim direct modem control. GitHub Actions builds the debug APK.

Build workflow trigger.
