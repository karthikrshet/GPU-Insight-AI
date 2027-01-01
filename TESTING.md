# Testing Guide

## Unit Tests
```bash
./gradlew testDebugUnitTest
```
Location: `app/src/test/`

### What they test
- The real app starts, shows each GPU once and opens its screens
- Room: the newest row of each GPU, and removing old rows
- Gemini, Prometheus and Triton with made-up answers
- The calculations, the repository and the view model

## Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## Test Libraries
- JUnit 4, Mockito and Mockito-Kotlin
- Robolectric, which runs Android code without a phone
- Kotlin Coroutines Test and Compose UI Test
