# Seven Segment

A tiny native Android display simulator. Select a decimal digit, toggle segments
A–G independently, or switch them all off/on. A is the top segment, B–F go
clockwise around the outside, and G is the middle. The bit mask is shown as
binary (G…A) and hexadecimal. State is retained through activity recreation.
No internet access, accounts or Android permissions are required.

## Build and verification

Kotlin + Jetpack Compose, with a dependency-free Java transition model.
Android API 24+, compile/target API 35. JDK 17, Gradle 8.10.2.
Run `gradle :app:testDebugUnitTest :app:assembleDebug` in an Android SDK environment.
CI runs JVM tests covering the digit truth table, all 128 masks, 896 exhaustive
toggle transitions, and 16,384 seeded mixed events. These are not device tests.

Actions uploads the exact verified debug APK with build metadata and certificate
fingerprint. App Info reads installed version name/code and exposes build source.
The separate `apk-counter` branch durably allocates increasing version codes
via non-force fast-forward pushes; never delete or reset it. No latest pointer
is overwritten. First-slice debug builds use ephemeral debug signing; installing
a subsequent CI build over an existing installation is **not guaranteed**.
Configure a secure stable debug signing identity before recurring distribution.
No production signing or publishing is configured.

The initial UI and activity lifecycle still require emulator/device validation.
