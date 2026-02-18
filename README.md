# BWReader

## Overview

Android client for collecting NeuroSky brainwave data, storing sessions/waves locally, and syncing packets to backend APIs.

## Scope in BrainWaves

- In-scope as mobile capture path
- Uses NeuroSky SDK and backend sync integration

## Tech Stack

- Kotlin + Android
- Room (local persistence)
- Retrofit (remote sync API)
- NeuroSky SDK dependency: `com.github.anboralabs:neuro-sky-sdk`
- Gradle

## Build

```bash
./gradlew clean build
```

## Run

- Open in Android Studio
- Build and run module `app`

## Key Configuration / Integration

- Retrofit base URL: `app/src/main/java/com/globant/bwreader/internal/injection/Injection.kt`
- Local DB: `app/src/main/java/com/globant/bwreader/data/repository/local/db/BrainWaveDatabase.kt`
- NeuroSky integration: `app/src/main/java/com/globant/bwreader/data/neurosky/NeuroSkyManager.kt`
- Legacy backend endpoint:
  - `/api/core-engine/packet/raw/receive/{deviceId}/{sessionId}`

## Status / Notes

- Base URL is currently environment-specific and should be externalized.
- Target architecture should migrate writes through a dedicated API gateway.