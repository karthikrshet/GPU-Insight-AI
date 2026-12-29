# GPU Insight AI

An Android app in Kotlin that shows what a monitor for a GPU cluster could look like.

> **This is a design study with made-up data.** [`TelemetryPoller`](app/src/main/java/com/example/data/TelemetryPoller.kt) creates random values for eight imaginary H100 cards. The app is not connected to any GPU, and it is not made or endorsed by NVIDIA.

## What is in it

| | |
| --- | --- |
| **Screens** | Dashboard, alerts, topology, benchmark and processes, in Jetpack Compose |
| **Calculations** | Health score, energy use and CO₂, memory trends, and an explanation of common out-of-memory errors, most of them with unit tests |
| **Gemini** | Explains an error message that you paste, if you add your own key |
| **Structure** | MVVM with Hilt, Room, WorkManager and StateFlow |

The classes for Prometheus and Triton are written, but no screen uses them.

## What does not work

There is no Gradle wrapper in the repository, so the build in CI fails. You need Android Studio, or Gradle and the Android SDK, to try it.

[Apache 2.0](LICENSE)
