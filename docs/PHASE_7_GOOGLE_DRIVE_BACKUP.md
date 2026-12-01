# Phase 7 — Google Drive Backup & Evidence Sync Documentation

## Overview
Phase 7 implements optional Google Drive backup and evidence synchronization for **SnooperStop**. It integrates with the official Google Drive REST API (`POST https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart`) using the narrowest application-owned scope (`https://www.googleapis.com/auth/drive.file`). All backed-up evidence files remain fully encrypted via Android Keystore (AES-256-GCM) as established in Phase 3.

---

## Architecture & Components

1. **`BackupHistoryEntity` & Room Migration (`MIGRATION_4_5`)**:
   - Tracks backup history operations, file sizes, remote file IDs, and synchronization statuses (`BACKED_UP`, `FAILED`).
   - Safe migration from Room database version 4 to version 5.

2. **`DriveApiClient`**:
   - Performs secure HTTPS multipart file uploads to Google Drive using `HttpURLConnection` and OAuth Bearer tokens.

3. **`BackupRepository` & `BackupViewModel`**:
   - Coordinates Room database metadata and Google Drive sync operations.

4. **Privacy & Consent**:
   - Backup is entirely optional. Plaintext evidence is never uploaded; only encrypted evidence payloads generated locally are backed up.
