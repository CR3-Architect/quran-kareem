# Quran Kareem (Native Android — Kotlin / Jetpack Compose)

Offline-first, privacy-first, zero-account Quran Kareem Android foundation scaffolded to match every locked-in architecture decision.

## Key Architecture Decisions Applied
- **Stack:** AGP `9.5.3` (built-in Kotlin — no `org.jetbrains.kotlin.android`), Kotlin `2.5.0`, KSP `2.3.9` (no `kapt`), Compose BOM `2026.12.00` (Material 3 only), Navigation 3 (`1.2.2`), Hilt `2.60.1`, Room `3.0.3` + `sqlite-bundled:2.7.1` (16 KB `.so` aligned), DataStore `1.3.0`, Media3 `1.11.2`, `adhan2:0.0.7`, Google Tink `1.24.0`, Chrome Custom Tabs (`browser:1.10.0`).
- **4-Tab Floating Pill Bottom Navigation (Telegram-style):** `Home` · `Quran` · `Materials` (2×2 hub: Prayer & Azan, Tafseer, Dua & Azkar, Masail & Hadith) · `Settings`.
- **Multi-Line Mushaf Support:** `AYAH_LIST`, `MADANI_15_LINE` (604p), `INDOPAK_15_LINE` (611p), `INDOPAK_16_LINE` (548p), `INDOPAK_13_LINE` (849p), and `INDOPAK_14_LINE` (640p), with **forced RTL swipe** regardless of app UI language.
- **Security & Privacy:**
  - Detached Ed25519 manifest signature check via **Google Tink** (API 24+ compatible — avoids JCA Ed25519 API 33 requirement).
  - Double SHA-256 verification + bounded streaming gunzip bomb protection (`PackArchiveInstaller.kt`).
  - HTTPS-only `network_security_config.xml`.
  - Auto Backup & device transfer restricted strictly to `local_state.db` (`-wal`/`-shm`) and `datastore/` (`PRAGMA wal_checkpoint(TRUNCATE)` on `MainActivity.onStop()`).
  - Private Google Form support flow (`WebReportLauncher.kt`) with strictly non-personal metadata.

## Included Screens & Unit Tests
- **Screens:** `HomeScreen`, `AyahListReaderScreen` (true color-coded Tajweed, single-vector tinted `SurahHeaderBanner`, `TajweedLegendSheet`), `MushafReaderScreen` (forced RTL swipe + 13/14/15/16-line layouts), `MaterialsScreen` (2×2 hub), `PrayerAzanScreen` (offline `adhan2`, Karachi/Hanafi defaults, just-in-time Android 14–16 permissions, `SensorManager` Qibla compass), `TafseerScreen`, `DuaAzkarScreen` (*Hisn al-Muslim* + haptic Tasbih), `MasailHadithScreen` (madhhab tags, scholar sources, disclaimer), `SettingsScreen` + `SettingsSheets`, and floating `QuranIslandPlayer`.
- **Unit tests (`app/src/test/`):** `TajweedTextParserTest`, `PackArchiveInstallerTest`, `ArabicNormalizerTest`, `PrayerCalculationTest`.
- **Starter resources:** Adaptive emerald open-Quran vector launcher icons (`res/mipmap-anydpi-v26/`), single tintable `bg_surah_banner_frame.xml`, all 9 launch UI locale `strings.xml` files (`en`, `ar`, `ur`, `ps`, `fa`, `id`, `bn`, `tr`, `fr`), and a valid starter schema `assets/db/quran_base.db` (Surah 1 & 112 + FTS5 + 3 core Duas).

## Required Before First Play Store Release Build
- `app/src/main/assets/db/quran_base.db` — Replace the starter sample DB with the full verified 114-surah / 6,236-ayah QUL/Tanzil import (`textPlain`, `textSearchClean`, `textTajweed`), preserving character-for-character equality when tags are stripped.
- `app/src/main/assets/fonts/` — Drop in verified `.ttf` / `.otf` fonts (`uthmani_hafs.ttf`, `indopak_nastaleeq.ttf`, `amiri_quran.ttf`, `vazirmatn_regular.ttf`). *(Compose uses TTF/OTF, not WOFF2.)*
- `app/src/main/assets/azan/` — Add 1–2 short default Azan MP3s (Makkah & Madinah).
- Play Store graphics: `512×512` 32-bit PNG icon and `1024×500` feature graphic.
- Update placeholder URLs in `app/build.gradle.kts` (`CDN_BASE_URL`, `SUPPORT_FORM_URL`, `PRIVACY_POLICY_URL`) and `WebReportLauncher.kt` form entry IDs, plus your Ed25519 public key in `ManifestVerifier.kt`.

## Pre-Release Verification Checklist
1. Open in **Android Studio Rabbit 3 (`2026.2.3 Patch 1`)** with **Gradle `9.6.0` / JDK 17+** (run `gradle wrapper --gradle-version 9.6.0` or let Android Studio configure the wrapper), verify exact KSP patch matching Kotlin `2.5.0`, and bump `compileSdk` if Compose/Coil requires `37`/`37.1`.
   *(Note: This source archive was generated on a Linux host with Gradle 8.8 preinstalled, so full AGP 9.5.3 compilation and unit test execution were **not** run in-VM.)*
2. Run unit tests: `./gradlew testDebugUnitTest`.
3. Verify 16 KB `.so` page-size alignment on the R8-minified `.aab`/`.apk` via APK Analyzer or `readelf -l`.
4. Verify protected system broadcasts on Android 14–16 via `adb`:
   ```bash
   adb shell am broadcast -a android.intent.action.TIMEZONE_CHANGED -p com.yourapp.qurankareem.debug
   adb shell dumpsys deviceidle force-idle
   ```
5. Complete license/attribution audit for every Day-1 translation, tafseer, reciter, and font edition on the Credits screen before hosting on CDN.
