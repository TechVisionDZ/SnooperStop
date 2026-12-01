# Phase 3 — Evidence Capture & Protection Documentation

## Overview
Phase 3 implements a secure, consent-based evidence management system for **SnooperStop**. It enforces strict privacy controls, local-only encrypted storage using Android Keystore (AES-256-GCM), SHA-256 integrity verification, and explicit user-authorized capture sessions.

---

## Architecture & Components

1. **`EvidenceEntity` & Room Migration (`MIGRATION_1_2`)**:
   - Stores metadata (file name, MIME type, file size, timestamp, SHA-256 hash, encryption version, consent status, and storage status).
   - Safe Room migration from version 1 to version 2 without data loss.

2. **`EvidenceEncryptionManager`**:
   - Utilizes Android Keystore (`AndroidKeyStore`) to generate and manage hardware/software-backed AES-256 keys.
   - Encrypts and decrypts evidence bytes using AES/GCM/NoPadding with unique initialization vectors (IVs).

3. **`EvidenceIntegrityManager`**:
   - Computes and verifies SHA-256 hashes to guarantee data integrity.

4. **`EvidenceStorageManager` & `EvidenceRepository`**:
   - Stores encrypted evidence files in internal app storage (`context.filesDir/evidence`).
   - Coordinates database CRUD operations and encrypted file persistence.

5. **Consent & Capture Flow**:
   - Strict explicit user consent dialog prior to capturing any evidence. No background surveillance or automatic capture from Device Administrator callbacks.
