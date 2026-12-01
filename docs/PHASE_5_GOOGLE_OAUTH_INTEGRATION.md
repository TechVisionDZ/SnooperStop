# Phase 5 — Google OAuth 2.0 Integration Documentation

## Overview
Phase 5 establishes a secure, modular Google authorization foundation for **SnooperStop**. It implements incremental authorization using Google Identity Services, enforcing strict scope management and ensuring that Google integration remains entirely optional. Core security monitoring, local Room storage, evidence capture, and location features function fully without a Google account.

---

## Architecture & Components

1. **`GoogleAuthorizationManager`**:
   - Manages interaction with Google's `AuthorizationClient` and `AuthorizationRequest`.
   - Handles sign-in authorization requests, access revocation, and token clearing.

2. **`GoogleAuthorizationCoordinator`**:
   - Manages incremental authorization and scope tracking.
   - Enforces the principle of least privilege by requesting only narrow, feature-specific scopes when needed.

3. **`GoogleAuthorizationRepository` & `GoogleAuthorizationViewModel`**:
   - Exposes reactive lifecycle-aware authorization states (`GoogleAuthorizationState`) to the Compose UI.

4. **Deferred Scopes Policy**:
   - **Phase 6 (Gmail Reporting):** `https://www.googleapis.com/auth/gmail.send` (Deferred until Gmail reporting is explicitly enabled).
   - **Phase 7 (Google Drive Backup):** `https://www.googleapis.com/auth/drive.file` (Deferred until Drive backup is explicitly enabled).

---

## Security & Privacy Requirements
- **Optional Feature:** SnooperStop never mandates a Google account or external backend connection.
- **No Token Storage in Room:** Access tokens and sensitive credentials are never stored in Room or plaintext preferences.
- **Incremental Authorization:** Scopes are never requested all at once during initial app setup.
