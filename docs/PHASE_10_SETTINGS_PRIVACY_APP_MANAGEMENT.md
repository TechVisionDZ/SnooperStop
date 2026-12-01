# Phase 10 — Settings, Privacy Controls & Application Management Documentation

## Overview
Phase 10 implements a centralized Settings and Privacy Management system for **SnooperStop**. It allows users to manage appearance themes (Dark, Light, System), view centralized privacy disclosures, inspect application metadata, and access permission and storage management.

---

## Architectural Components

1. **`SettingsRepository` & `SettingsViewModel`**:
   - Manages theme mode persistence (`snooperstop_prefs`) and calculates local storage stats across database tables and evidence files.

2. **Screens & Management Interfaces**:
   - `SettingsHomeScreen.kt`: Central settings hub.
   - `PrivacyDashboardScreen.kt`: Comprehensive privacy disclosures.
   - `AboutScreen.kt`: Package, SDK version, and application metadata.

3. **Theme Management**:
   - Live theme switching (System, Light, Dark) integrated into `SnooperStopTheme` in `MainActivity.kt`.
