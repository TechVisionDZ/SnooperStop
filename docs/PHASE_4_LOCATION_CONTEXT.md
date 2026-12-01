# Phase 4 — Location & Incident Context Documentation

## Overview
Phase 4 implements an optional, consent-based location context system for **SnooperStop**. It allows users to capture location snapshots explicitly, encrypts latitude and longitude coordinates at rest using Android Keystore (AES-256-GCM), associates location data with security incidents, and handles permission revocation gracefully without breaking application core functionality.

---

## Architecture & Components

1. **`LocationSnapshotEntity` & Room Migration (`MIGRATION_2_3`)**:
   - Stores encrypted latitude, encrypted longitude, initialization vectors (IVs), accuracy in meters, provider, precision (`FINE` or `COARSE`), capture timestamp, and consent status.
   - Safe migration from Room database version 2 to version 3.

2. **`LocationCaptureManager`**:
   - Integrates Google Play Services Fused Location Provider client (`getCurrentLocation`) for precise or approximate location retrieval upon explicit user action.

3. **`LocationRepository`**:
   - Coordinates encryption and decryption of coordinates using `EvidenceEncryptionManager` (AES-256-GCM) and Room data access.

4. **Consent & UI Workflow**:
   - Explicit user consent dialog and foreground location permission request. No background location tracking, no continuous GPS polling, and no location access while the device is locked.
