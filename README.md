# Lantern Grove

A five-light game for a front camera. Relax to arm a lantern, smile to light it, then release before the next one. No tapping once the round starts. The live label and hold percentage make the control visible without previewing your face. This is a gesture toy, not an inference about mood.

## Build and play

1. Use Android Studio with JDK 17, Android SDK Platform 36.1, Gradle 9.3.1 and an arm64 Android 9+ phone with a front camera and internet. Open the repository root. Run `gradle testDebugUnitTest assembleDebug` or use the Android CI workflow and download LanternGrove-debug from the run summary. The APK is under build/outputs/apk/debug. The build stages the four Kotlin files from the project root.
2. Get your own developer key at [Presage](https://physiology.presagetech.com/). Enter it on the phone each time. Never include it in source, issue reports or demo footage. No shared credentials.
3. Face a steady light, read the consent text, opt in and select Start with camera. Grant the Android camera prompt. Wait for LIVE. Hold a relaxed expression for 360 ms, then smile for 620 ms. Repeat five times. Other signals interrupt the hold. A gap over 1.4 seconds disarms the gate.
4. Stop ends the session. The app also requests a stop on pause, on victory or after two minutes of active gameplay. If the SDK reports a stop failure close the app. Android settings can revoke camera permission.

## Signal path

MainActivity requests only SmartSpectra 3.5.0 EXPRESSIONS, subscribes to sdk.metrics and reads the strongest positive score from the latest face expression. HAPPY and NEUTRAL are game controls. Round.kt uses elapsed time and Garden.kt draws the lights. RoundTest.kt checks release, signal gaps and the five-light cap. There is no simulated input in gameplay.

## Consent and data

No camera access before opt-in. No frame preview, file storage, app analytics, ad SDKs, generative AI services or app-level signal uploads. The SDK handles camera processing, API authentication and network service requests. The app disables optional SmartSpectra telemetry and bitmap output. It does not promise offline processing. See [Presage telemetry](https://smartspectra.presagetech.com/docs/telemetry-and-privacy) and [privacy policy](https://presagetech.com/legal/privacy-policy) for provider handling and retention. The app clears the key field on start, does not save it and keeps game state in memory. Close the process to discard session memory. A screen recording is a separate user action. Only share gameplay, never a key, camera image or notifications.

Built for the Presage SmartSpectra SDK Challenge, Round Two. AI assistance was used to write code and documentation.
