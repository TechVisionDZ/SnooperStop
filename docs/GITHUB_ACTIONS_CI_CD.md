# SnooperStop GitHub Actions CI/CD Documentation

This document outlines the architecture, security practices, and usage instructions for the automated GitHub Actions CI/CD pipelines in the **SnooperStop** Android project.

---

## 1. Overview of Workflows

SnooperStop uses two primary GitHub Actions workflows:
1. **CI Workflow (`ci.yml`)**: Automatically validates code health, runs debug unit tests, executes lint checks, and builds/uploads debug APKs on pushes and pull requests to `main`.
2. **Release Workflow (`release.yml`)**: Automatically validates version tags (`v*`), decodes and sets up the production keystore securely, runs release unit tests and lint checks, builds a signed release APK, verifies the APK signature and alignment, generates SHA-256 checksums, compiles changelogs, publishes a GitHub Release with signed artifacts, and securely wipes temporary keystore files.

---

## 2. CI Workflow (`ci.yml`)

### Triggers
- Pushes to `main`.
- Pull requests targeting `main`.
- Manual workflow dispatch (`workflow_dispatch`).

### Steps Executed
1. **Checkout Code**: Uses `actions/checkout@v4`.
2. **Setup JDK 17**: Configures Eclipse Temurin JDK 17 with Gradle dependency caching.
3. **Gradle Wrapper Validation**: Validates wrapper integrity using `gradle/actions/wrapper-validation@v4`.
4. **Debug Unit Tests**: Runs `./gradlew testDebugUnitTest`.
5. **Debug Lint**: Runs `./gradlew lintDebug`.
6. **Assemble Debug**: Runs `./gradlew assembleDebug`.
7. **Artifact Upload**: Uploads `app-debug.apk` as a GitHub Actions artifact (retained for 14 days).
8. **Job Summary**: Appends build results to GitHub Step Summary.

---

## 3. Signed Release Workflow (`release.yml`)

### Triggers
- Pushes matching git tags `v*` (e.g., `v1.0.0`).
- Manual workflow dispatch (`workflow_dispatch`) with a required `tag_name` input.

### Security Architecture & Keystore Handling
- **Zero Committed Secrets**: No signing credentials, keystore files, or passwords are committed to the repository.
- **Base64 Decoding**: The production keystore is stored securely as a GitHub Repository Secret (`SNOOPERSTOP_KEYSTORE_BASE64`) and decoded strictly inside the ephemeral GitHub Actions runner into `$RUNNER_TEMP`.
- **Permissions Lockdown**: Temporary keystore file permissions are restricted (`chmod 600`).
- **Guaranteed Cleanup**: A post-job cleanup step (`if: always()`) securely deletes the temporary keystore file immediately upon job completion, failure, or cancellation.
- **Leak Prevention**: Shell tracing (`set -x`) is disabled, and environment secrets are passed explicitly only to Gradle build and signing steps.

### Release Steps
1. **Validation & Tag Check**: Verifies that the release tag matches semantic versioning (`vMAJOR.MINOR.PATCH`).
2. **Secure Keystore Provisioning**: Decodes `SNOOPERSTOP_KEYSTORE_BASE64` to `$RUNNER_TEMP/SnooperStop-release.jks`.
3. **Release Testing & Linting**: Runs `./gradlew testReleaseUnitTest` and `./gradlew lintRelease`.
4. **Signed Release Build**: Runs `./gradlew assembleRelease` using environment signing variables (`SNOOPERSTOP_KEYSTORE_PATH`, `SNOOPERSTOP_KEYSTORE_PASSWORD`, `SNOOPERSTOP_KEY_ALIAS`, `SNOOPERSTOP_KEY_PASSWORD`).
5. **Signature & Alignment Verification**: Uses Android SDK build-tools `apksigner` and `zipalign` to verify v2+ signature validity and 4-byte APK alignment.
6. **Checksum Generation**: Computes SHA-256 checksums for the signed APK (`SHA256SUMS.txt`).
7. **Release Notes Compilation**: Extracts git commit history between tags.
8. **GitHub Release Publication**: Uploads `app-release.apk` and `SHA256SUMS.txt` to GitHub Releases.

---

## 4. Required GitHub Secrets

Configure the following secrets under **Repository Settings > Secrets and variables > Actions**:

| Secret Name | Description |
| :--- | :--- |
| `SNOOPERSTOP_KEYSTORE_BASE64` | Base64-encoded string of the `SnooperStop-release.jks` production keystore |
| `SNOOPERSTOP_KEYSTORE_PASSWORD` | Keystore store password |
| `SNOOPERSTOP_KEY_ALIAS` | Private key alias (`snooperstop_release`) |
| `SNOOPERSTOP_KEY_PASSWORD` | Private key password |

---

## 5. How to Create a Release Tag

To trigger a signed release build and publication:
```bash
git tag v1.0.0
git push origin v1.0.0
```

---

## 6. Artifact Verification (Local Verification)

To verify a downloaded release APK locally:
```bash
# Verify alignment
zipalign -c -v 4 app-release.apk

# Verify signature and certificates
apksigner verify --verbose --print-certs app-release.apk

# Verify SHA-256 checksum
sha256sum -c SHA256SUMS.txt
```
