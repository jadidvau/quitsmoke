# QuitSmoke

**Crafted by [Jadid Mollik](https://jadidmollikiub.netlify.app)**

A calm, editorial, offline-first quit-smoking and daily spending tracker built natively for Android with **Kotlin**, **Jetpack Compose**, and **Room**, designed specifically for Bangladesh (BDT `৳`).

## Highlights
- **Clearing Smoke Hero Canvas** — subtle sinusoidal smoke wisps thin out progressively into clear sunlit air as your smoke-free streak grows (respects system reduced-motion).
- **Interactive Slip Animation** — logging a cigarette triggers a restrained ember glow, curling smoke dissipation, rolling savings deduction, and haptic feedback.
- **Bangladesh Cigarette Brand Catalog** — pre-seeded across Ultra-High, High, Medium, and Low tiers with editable `৳` per-stick prices, pack prices, and custom brand support.
- **Body Recovery Timeline & 4-7-8 Craving Rescue** — clinical recovery milestones from 20 minutes to 1 year, ambient lung recovery pulse, and a guided breathing modal.
- **Daily Insights (45+ offline tips)** — rotates automatically each calendar day with bookmarking and yesterday's tip view.
- **Analytics & Savings Goals** — animated 7-day / 30-day saved vs. lost bars and personal `৳` goal tracking.
- **Bilingual (English & বাংলা)**, full Light & Dark editorial themes, JSON Export/Import backup, optional WorkManager morning/evening reminders, and zero mandatory cloud accounts.
- **In-App Auto-Updater** — checks `JadidMollik/quitsmoke` GitHub Releases (every 6 hours or manually in Settings) and installs newer signed APKs in place via `FileProvider`.

## GitHub Actions Signing Secrets Setup
Every release APK **must** be signed with the exact same keystore certificate so users can update in place without uninstalling or losing local data.

### 1. Generate a Release Keystore (one time)
```bash
keytool -genkeypair -v \
  -keystore quitsmoke-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

### 2. Encode the Keystore to Base64
- **macOS / Linux:**
  ```bash
  base64 -i quitsmoke-release.jks | tr -d '\n' > keystore.b64
  ```
- **Windows (PowerShell):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("quitsmoke-release.jks")) | Out-File -Encoding ascii keystore.b64
  ```

### 3. Add 4 Repository Secrets
In GitHub, open **`JadidMollik/quitsmoke` → Settings → Secrets and variables → Actions → New repository secret**:
| Secret Name | Value |
| --- | --- |
| `KEYSTORE_BASE64` | Contents of `keystore.b64` (single line) |
| `KEYSTORE_PASSWORD` | Your keystore store password |
| `KEY_ALIAS` | `upload` (or the alias you chose) |
| `KEY_PASSWORD` | Your key password |

Never commit `*.jks` or `keystore.b64` to Git.

## Publishing an Update
1. Bump `versionCode` and `versionName` in `app/build.gradle.kts` (e.g., `versionCode = 2`, `versionName = "1.1.0"`).
2. Commit and push to `main`:
   ```bash
   git add -A
   git commit -m "Release v1.1.0"
   git push origin main
   ```
3. Tag and push to trigger a GitHub Release automatically:
   ```bash
   git tag v1.1.0
   git push origin v1.1.0
   ```
4. GitHub Actions builds `QuitSmoke-v1.1.0.apk`, signs it with your keystore, uploads it as an Artifact, and publishes the Release. Installed apps will detect it automatically!

> **Note:** If installing a release APK over a debug build fails with a signature mismatch, uninstall the debug build once before switching to the consistently signed release APK.
