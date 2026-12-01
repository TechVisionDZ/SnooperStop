# Phase 9 — Onboarding, Permission Management & User Guidance Documentation

## Overview
Phase 9 introduces a modern first-launch onboarding workflow, contextual permission education, an in-app offline help center, and permission status tracking for **SnooperStop**.

---

## Key Components

1. **First-Launch Onboarding (`OnboardingScreen.kt`)**:
   - 4-step wizard: Welcome, How It Works, Privacy First Guarantee, and Protection Setup.
   - Persistence managed via SharedPreferences (`snooperstop_prefs`).

2. **In-App Help Center (`HelpCenterScreen.kt`)**:
   - 10 offline help articles covering security monitoring, Device Admin, evidence encryption, location privacy, Gmail API, and Google Drive sync.

3. **Permission Status Management (`PermissionStatusRepository.kt`)**:
   - Queries system permission states dynamically without storing stale permission state in database.
