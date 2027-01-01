# GPU Insight AI

An Android app in Kotlin that shows what a monitor for a GPU cluster could look like.

> **This is a design study with made-up data.** [`TelemetryPoller`](app/src/main/java/com/example/data/TelemetryPoller.kt) creates random values for eight imaginary H100 cards. The app is not connected to any GPU, and it is not made or endorsed by NVIDIA.

## What is in it

| | |
| --- | --- |
| **Screens** | Dashboard, AI advisor, alerts, processes and security, in Jetpack Compose. Topology, benchmark and settings are written, but not linked yet |
| **Calculations** | Health score, energy use and CO₂, memory trends, and an explanation of common out-of-memory errors, most of them with unit tests |
| **Gemini** | Explains an error message that you paste, if you add your own key |
| **Structure** | MVVM with Hilt, Room, WorkManager and StateFlow |

The classes for Prometheus and Triton are written, but no screen uses them.

## Try it

You need the Android SDK and Java 17. Android Studio has both.

```bash
./gradlew testDebugUnitTest   # the tests, no phone needed
./gradlew installDebug        # puts the app on a connected phone or emulator
```

For Gemini, add your own key to `local.properties` in the main folder. Git ignores that file.

```
GEMINI_API_KEY=your-key
```

The key becomes part of the app, so do not give an app that you built with your key to other people.

[Apache 2.0](LICENSE)
