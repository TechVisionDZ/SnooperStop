# Phase 2 — Security Detection Engine Documentation

## Overview
Phase 2 implements the core security monitoring and incident detection engine for **SnooperStop**. It leverages Android's official `DeviceAdminReceiver` framework with `USES_POLICY_WATCH_LOGIN` policy to detect lock-screen authentication events (`onPasswordFailed` and `onPasswordSucceeded`) securely and robustly.

---

## Architecture & Components

1. **`SnooperStopDeviceAdminReceiver`**:
   - Extends `DeviceAdminReceiver`.
   - Captures `onPasswordFailed()` and increments consecutive failed attempt counters.
   - Captures `onPasswordSucceeded()` and resets consecutive failure counters while logging success outcomes (or successful authentication after previous failures).
   - Uses `goAsync()` and background coroutines (`Dispatchers.IO`) to safely persist security incidents to the Room database without blocking the main thread.

2. **Room Database (`AppDatabase`, `IncidentEntity`, `IncidentDao`, `IncidentRepository`)**:
   - Local-first architecture persisting UTC epoch timestamps, failure counts, and event types (`FAILED`, `SUCCEEDED_AFTER_FAILURE`, `SUCCEEDED`).
   - Exposes reactive Kotlin Flows for observable dashboard statistics and historical lists.

3. **`SecurityMonitor`**:
   - Encapsulates interaction with `DevicePolicyManager` to verify Device Administrator activation status.

4. **ViewModels & UI**:
   - `DashboardViewModel` & `IncidentHistoryViewModel`: Lifecycle-aware state flows (`StateFlow`).
   - Dashboard UI: Real-time protection status indicator, security statistics, recent activity, and explicit Device Administrator activation workflow.
   - Incident History UI: Chronological log with deletion and history clearing capabilities.

---

## Android Platform Limitations & Security Assumptions

- **No Credential Access**: SnooperStop never accesses, intercepts, or stores user PINs, passwords, or biometric patterns.
- **OEM Variations**: Lock-screen event reporting via `DeviceAdminReceiver` depends on OEM implementation and Android version policies.
- **Device Administrator Dependency**: Core detection requires explicit user activation of Device Administrator privileges.
