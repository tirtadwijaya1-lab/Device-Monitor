# Secure Telemetry & Device Health Monitor

A modular Native Kotlin Android App with background telemetry engine and monitoring dashboard built to demonstrate **code-as-a-library (Modular)**, **background batching & Work Manager**, and **SSL pinning**.

---

## Overview & Goals

Frequent real-time telemetry calls from mobile clients drain device battery and create high backend server costs. At the same time, enterprise terminal applications require strict protection against Man-in-the-Middle (MITM) attacks and compromised runtime environments.

**Device Monitor** solves both challenges by:
1. **Queuing & Batching Locally:** Capturing device health and operational events into a local **Room** database and flushing them in single batched JSON payloads via **Android WorkManager**—drastically reducing API call volume.
2. **Hardening the Transport & Runtime Layers:** Enforcing dynamic **OkHttp SHA-256 Certificate Pinning** (designed for runtime updates via Firebase Remote Config) alongside synchronous **root/tamper detection** on startup.

---

## Key Engineering Highlights

* **Modular "Code as a Library" Architecture:** Decoupled into independent Android library modules (`:core:security`, `:core:network`, `:feature:telemetry`) with strict `internal` visibility boundaries so networking implementation details never leak into feature layers.
* **Dynamic SSL Certificate Pinning:** Abstracts pin retrieval behind `CertificatePinProvider` so SHA-256 public key hashes can be rotated remotely without forcing an app store update.
* **Runtime Device Integrity Gate:** Synchronously checks for `su` binaries, `test-keys` build tags, and known root management packages before allowing background syncs.
* **Resilient Background Execution:** Uses `HiltWorker` (`CoroutineWorker`) with network connectivity constraints, battery-not-low checks, exponential backoff retries on `5xx`/network timeouts, and max-attempt guards (`runAttemptCount`).
* **Automated Testing & CI/CD:** Includes JVM unit and integration tests using **MockK** and **OkHttp `MockWebServer`** (verifying batch cleanup, `503` retries, and `SSLPeerUnverifiedException` enforcement), automated via **GitHub Actions**.

---

### Folder Structure

```text
device-monitor/
├── .github/
│   └── workflows/
│       └── android-ci.yml                  # Automated unit tests + debug APK build
├── app/                                    # Thin UI shell + Hilt Application setup
│   └── src/main/java/com/example/devicemonitor/
│       ├── ui/
│       │   ├── HomeScreen.kt               # Monitor dashboard
│       │   └── HomeViewModel.kt            # App ViewModel
│       ├── DeviceMonitorApp.kt             # Initializes Hilt WorkManager + Periodic Sync
│       └── MainActivity.kt
├── core/
│   ├── security/                           # :core:security (Android Library)
│   │   └── src/main/java/.../security/
│   │       ├── SecurityModule.kt           # Binds SSL pinning & Root detection
│   │       ├── CertificatePinProvider.kt   # SSL Pinning
│   │       └── DeviceIntegrityChecker.kt   # Root/tamper Detection
│   └── network/                            # :core:network (Android Library)
│       └── src/main/java/.../network/
│           ├── NetworkModule.kt            # OkHttp + CertificatePinner + Retrofit
│           └── TelemetryApi.kt             # REST POST endpoint
└── feature/
    └── telemetry/                          # :feature:telemetry (Android Library)
        └── src/main/java/.../telemetry/
            ├── data/
            │   ├── TelemetryDao.kt         # Room local queue queries
            │   ├── TelemetryEntity.kt      # Room data model
            │   └── TelemetryRepository.kt  # Telemetry repository implementation
            ├── di/
            │   └── TelemetryModule.kt      # Room & Repository DI
            └── worker/
                └── TelemetrySyncWorker.kt  # Periodic WorkManager (15 minutes sync)
```

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Concurrency** | Kotlin, Coroutines, `StateFlow` |
| **UI** | Jetpack Compose, Material 3 |
| **Dependency Injection** | Dagger Hilt, `@HiltWorker`, KSP |
| **Background & Storage** | AndroidX WorkManager, Room (SQLite) |
| **Networking & Security** | Retrofit 2, OkHttp 4 (`CertificatePinner`), Android `PackageManager` / `Build` integrity checks |

---

## Sample Batched Telemetry Payload

Instead of sending individual network requests per event, `TelemetryRepository` wraps queued events into a single JSON envelope with shared device metadata:

```json
{
  "batch_id": "b7e21a90-4f3b-4c9a-8d12-9a1b2c3d4e5f",
  "sent_at_utc": "2026-12-03T05:00:00Z",
  "device_context": {
    "terminal_id": "TERM-JKT-042",
    "app_version": "1.0.0",
    "os_version": "Android 14",
    "device_model": "Pixel 7",
    "is_rooted": false
  },
  "events": [
    {
      "event_id": "evt_101",
      "timestamp_utc": "2026-12-03T04:55:10Z",
      "category": "NETWORK_HEALTH",
      "name": "api_latency_check",
      "metrics_json": "{\"duration_ms\": 182, \"status_code\": 200}"
    }
  ]
}
```

---
