# Phase 6 — Gmail Incident Reporting Documentation

## Overview
Phase 6 implements a secure, user-controlled Gmail incident reporting system for **SnooperStop**. It integrates with the official Gmail API (`POST /gmail/v1/users/me/messages/send`) using RFC-compliant MIME formatting and Base64 URL-safe encoding. It respects user privacy by requiring explicit confirmation for every email sent and requesting the narrowest required scope (`https://www.googleapis.com/auth/gmail.send`) incrementally.

---

## Architecture & Components

1. **`IncidentReportHistoryEntity` & Room Migration (`MIGRATION_3_4`)**:
   - Stores report sending history (recipient, subject, timestamp, status, error details, and attachment counts).
   - Safe migration from Room database version 3 to version 4.

2. **`GmailMessageBuilder`**:
   - Constructs RFC-compliant multipart MIME messages (UTF-8, Base64 URL-safe encoding without padding) supporting optional encrypted evidence attachments.

3. **`GmailApiClient`**:
   - Executes secure HTTPS POST requests to the Gmail REST API using `HttpURLConnection` and OAuth Bearer tokens.

4. **`IncidentReportGenerator` & `IncidentReportRepository`**:
   - Generates structured security incident reports combining incident metadata, optional location context, and user notes.

5. **Consent & UI Workflow**:
   - Requires explicit user confirmation prior to sending any report. No automatic sending, background emailing, or secret reporting.
