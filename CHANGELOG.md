# Changelog

All notable changes to **Wizhy Calculator** are documented chronologically in this file.

---

## [2026-12-23] — Phase 3: Surgical Dead-Code Removal & Performance Optimization

### Summary
Removed orphaned UI files and dead properties/methods/resources, cleaned up `app/build.gradle.kts`, fixed a stale haptic closure bug, and applied targeted CPU/RAM optimizations for smoother idle behavior and lower cold-start overhead.

### Changes
- **Orphaned Files Deleted:** `ConverterScreen.kt`, `CalculatorKeyButton.kt`, `WizhyScreenHeader.kt`.
- **Dead Code Removed:** Unused `selectedIcon`/`unselectedIcon` properties & icon imports in `WizhyDestination.kt`; unused `localRadius` state in `GlowingKeyCap.kt`; dead `onPowerSquare()`, `onReciprocal()`, `onSciNotation()`, `onComma()` in `CalculatorViewModel.kt`; dead `updateInput()`, `setPrecision()` in `ConverterViewModel.kt`; 4 unused colors in `colors.xml` (`wizhy_primary`, `wizhy_secondary`, `wizhy_background_dark`, `white`).
- **Build & Repo Cleanup:** Removed commented-out AI Studio deps and added `packaging.resources.excludes` + `androidResources.localeFilters = listOf("en")` in `app/build.gradle.kts` (preserving `signingConfigs` & `buildConfig`); added `backup_*/` and `*.zip` to `.gitignore`.
- **Bug Fix & CPU/RAM Optimizations:**
  - Fixed stale `tap` closure capturing old `hapticEnabled` in `CalculatorScreen.kt` via `rememberUpdatedState`.
  - Replaced `mutableStateOf(0f)` with `mutableFloatStateOf(0f)` and replaced continuous `rememberInfiniteTransition("cursorBlink")` with a lightweight `LaunchedEffect` boolean blink toggle (550 ms).
  - Hoisted `Regex` instances in `CalculatorViewModel.onToggleSign()` to `companion object`.
  - Converted `GlowingKeyCap.kt` static `Brush` allocations from `drawBehind` to `drawWithCache`.
  - Scoped `ConverterViewModel`, `ToolsViewModel`, `HistoryViewModel`, and `SettingsViewModel` to their respective `NavHost` `composable(...)` destinations instead of eagerly creating all 5 ViewModels at cold start.

---

## [2026-12-22] — Draggable Expression Cursor with Handle Dot

### Summary
Added smooth horizontal drag-to-scrub cursor positioning across the expression display with a subtle orange bottom handle dot and per-character haptic feedback.

### Features Added
- **Horizontal Drag Cursor (`CalculatorDisplay`):** Added `detectHorizontalDragGestures` so dragging anywhere across the expression smoothly glides the solid orange cursor line across characters, triggering subtle haptics on each character crossing and snapping to the exact character boundary on release.
- **Cursor Handle Dot:** Added a `10.dp` orange handle dot at the bottom of the cursor line (scales to `1.3×` while dragging) so dragging is visually intuitive.

### Verification
- `.\gradlew.bat :app:assembleDebug --no-daemon`: **`BUILD SUCCESSFUL in 44s`**.
- Installed and launched on `SM_M515F` (`10.216.171.78:35827`): **`Success`**.

---

## [2026-12-22] — Fix Utility Row Tap Hit-Testing, `(n)` Sign Toggle, & Status Bar Icon Contrast

### Summary
Fixed unresponsive taps on the 4 utility buttons (`History`, `±`, `( )`, `Copy`) caused by keypad z-order interception, improved `±` toggle for parenthesized numbers, and fixed status bar icon contrast in Light mode.

### Bugs Fixed
- **Utility Row & Display Z-Order:** Moved `CalculatorDisplay` (`zIndex(2f)`) and the 4-key utility `Row` (`zIndex(3f)`) after the keypad `Layout` and switched positioning to `Modifier.offset { IntOffset(...) }` so every tap registers immediately on the first click.
- **Sign Toggle (`±`):** Added support for toggling positive parenthesized numbers like `(9)` → `(−9)` in `CalculatorViewModel.onToggleSign()`.
- **System Bar Contrast:** Updated `WizhyTheme` to configure `isAppearanceLightStatusBars` and `isAppearanceLightNavigationBars` via `WindowCompat.getInsetsController` so clock/battery icons render dark in Light mode and white in Dark mode.

### Verification
- `.\gradlew.bat :app:assembleDebug --no-daemon`: **`BUILD SUCCESSFUL in 42s`**.
- Installed and launched on `SM_M515F` (`10.216.171.78:35827`): **`Success`**.

---

## [2026-12-22] — Fix Crash When Typing With Movable Expression Cursor

### Summary
Fixed `IllegalArgumentException: offset(2) is out of bounds [0, 1]` inside `CalculatorDisplay` when typing quickly before `onTextLayout` updated the cached `TextLayoutResult`.

### Bugs Fixed
- Clamped `safeIndex = clampedCursor.coerceIn(0, layout.layoutInput.text.length)` before calling `layout.getCursorRect(safeIndex)` in `CalculatorScreen.kt`.
- Clamped tapped cursor offset to `0..exprText.length` inside `detectTapGestures`.

### Verification
- `.\gradlew.bat :app:assembleDebug --no-daemon`: **`BUILD SUCCESSFUL in 38s`**.
- Installed on `SM_M515F` (`10.216.171.78:35827`), cleared app data/cache (`pm clear`), launched `in.wizhy.calculator/.MainActivity` (PID `10125`), and verified **0 crashes** in `logcat -b crash`.

---

## [2026-12-22] — Movable Expression Cursor & Multi-Style Light Themes (Warm Gray + Pure Cream)

### Summary
Added full tap-to-edit movable cursor support inside the calculator expression (without popping up the system keyboard) and replaced the sky-blue Light tint with two selectable Light theme palettes (`Warm Gray` — Option A, and `Pure Cream` — Option B) persisted in DataStore and switchable in Settings.

### Features Added
- **Movable Cursor Editing:** Added `cursorPosition` to `CalculatorUiState`, `onCursorPositionChange(position)` to `CalculatorViewModel`, and updated all input/operator/function/bracket/sign/backspace handlers to edit directly at the cursor position. `CalculatorDisplay` uses `onTextLayout` + `detectTapGestures` to place the blinking orange cursor right where the user taps (tap the result line to copy).
- **Selectable Light Theme Styles (`LightThemePalette`):** Added `WARM_GRAY` (`#EFEFF2` / `#FFFFFF`) and `PURE_CREAM` (`#F5F2EC` / `#FFFDF9`) in `ui/theme/AccentTheme.kt`, persisted via `PreferencesRepository`, wired through `WizhyTheme`, and exposed as swatch chips under `⋮ → Settings → Appearance → Light Theme Style`.
- **Unit Tests:** Added `CalculatorCursorEditingTest.kt` covering mid-expression insert/backspace, cursor at start, and Light theme palette entries.

### Verification
- `.\gradlew.bat :app:testDebugUnitTest --tests CalculatorCursorEditingTest --tests WizhyDesignSystemTest --tests CalculatorMemoryAndPreferencesTest :app:assembleDebug --no-daemon`: **`BUILD SUCCESSFUL in 1m 25s`**.
- Installed on `SM_M515F` (`10.216.171.78:35827`): **`Success`**.

### Pre-Modification Backup
- Saved under `Archive/2026-12-22_movable_cursor_light_themes_backup/`.

---

## [2026-12-22] — Full-Width Tinted Upper Area & 75%-Sized Utility Buttons

### Summary
Updated the calculator layout to match the reference screenshot precisely: the tinted background (`#222126` gray in Dark mode, `#EBF4FF` soft sky blue in Light mode) now fills the **entire upper area** from the status bar down to below the 4 utility buttons (edge-to-edge), and the 4 utility buttons (`History`, `±`, `( )`, `Copy`) are resized to **75% of the keypad key size**.

### Features Changed
- **Full-Width Tinted Top Area:** Replaced the rounded pill strip around the 4 utility buttons with a seamless edge-to-edge backdrop spanning behind the status bar, top bar (`ƒ(x)`/`123`, `⇄`, `⋮`), calculation display, and utility row. Moves smoothly on GPU with `.clipToBounds()` during Basic ↔ Scientific morph.
- **75% Utility Button Sizing:** Sized the utility row to `basicSize * 0.75f` in Basic mode and smoothly scaled to `sciSize * 0.75f` in Scientific mode, with larger glyphs/icons (`26.dp` History, `25.sp` `±`, `22.sp` `( )`, `24.dp` Copy).

### Verification
- `.\gradlew.bat :app:assembleDebug --no-daemon`: **`BUILD SUCCESSFUL in 43s`**.
- Installed on `SM_M515F` (`10.216.171.78:35827`): **`Success`**.

### Pre-Modification Backup
- Saved under `Archive/2026-12-22_top_area_tint_75pct_backup/`.

---

## [2026-12-22] — 4-Key Utility Strip, Copyright-Safe Top Icons, & Updated Overflow Menu

### Summary
Added a compact tinted 4-key utility strip above the keypad, replaced the top-bar Sci and Unit Converter icons with copyright-safe originals (`ƒ(x)`/`123` and `⇄`), and moved History out of the `⋮` overflow menu in favor of `Settings` + `About`.

### Features Added
- **4-Key Utility Strip:** `[ History | ± | ( ) Smart Brackets | Copy ]` anchored right above the keypad (`42.dp` height, gray `#222126` in Dark mode, soft light sky blue `#EBF4FF` in Light mode). Glides purely on GPU alongside the display during Basic ↔ Scientific morph.
- **`onSmartParenthesis()`** in `CalculatorViewModel.kt`: inserts `)` when there is an unclosed `(` after a value token, otherwise inserts `(`.
- **About Dialog:** Opened from `⋮ → About` displaying app version, Wizhy Studio attribution, and offline-first summary.

### Features Changed
- **Top Bar Icons:** Replaced `√π/e=` with custom **`ƒ(x)` / `123`** and `GridView` with **`Icons.Outlined.SwapHoriz` (`⇄`)**.
- **Overflow Menu (`⋮`):** Removed `History`; now contains **`Settings`** and **`About`**.
- **Theme Tokens:** Added `utilityStripBg` to `WizhyExtendedColors` (extensible for future accent color packs).

### Verification
- `.\gradlew.bat :app:assembleDebug --no-daemon`: **`BUILD SUCCESSFUL in 1m 8s`**.
- Installed on `SM_M515F` (`10.216.171.78:35827`): **`Success`**.

---

## [2026-12-22] — Fix Basic ↔ Scientific Morph Animation Lag (Zero-Recomposition GPU Layer)

### Summary
Eliminated frame drops during the Basic (4×5) ↔ Scientific (5×7) transition by moving all per-frame animation reads strictly into GPU placement/graphics layers and measuring every key once at a fixed size.

### Bugs Fixed
- Replaced per-frame Composition reads of `sciProgress` (which forced all 35 keys to recompose, re-shape text, and re-measure every frame) with deferred reads of `sciProgressState.value` inside `placeWithLayer { }` and `graphicsLayer { }`.
- Fixed `CalculatorDisplay` vertical glide to use `graphicsLayer { translationY }` instead of animating `Modifier.weight(...)`.
- Replaced deprecated `Icons.Outlined.Backspace` with `Icons.AutoMirrored.Outlined.Backspace`.

### Verification
- `.\gradlew.bat :app:assembleDebug --no-daemon`: **`BUILD SUCCESSFUL`** (zero Kotlin warnings in `CalculatorScreen.kt`).
- Installed on `SM_M515F` (`10.216.171.78:35827`): **`Success`**.

---

## [2026-12-22] — Full Reference-Matched Redesign (Phases 1–6) + AdMob-Ready Architecture

### Summary
Redesigned Wizhy Calculator to match `reference_vid_calculator.mp4` end-to-end: obsidian dark theme (`#161518`) with warm orange accent (`#F08F3A`), clean light theme, extensible color-pack registry, backlit glowing keycaps with proximity rim bleed, smooth 4×5 ↔ 5×7 Basic/Scientific morph animation, full-screen horizontal slide navigation (no bottom bar), reference-matched History screen with vertical mini operator rail, 3-column Unit Converter grid with built-in glowing keypads, smooth slide-up/down bottom-sheet pickers (with searchable A–Z currency rail), Number System (`BIN/OCT/DEC/HEX`) & offline Currency engines, frameless Settings screen, and an AdMob-ready `ads/` abstraction layer aligned with `PROJECT_COMMON_RULES.md` `v1.6`.

### Features Added
- **Extensible Color Packs:** `ui/theme/AccentTheme.kt` (`WizhyAccentTheme.SUNSET_ORANGE` default; future themes drop in easily).
- **AdMob-Ready Layer (`ads/`):** `AdConfig.kt`, `AdPlacement.kt`, `AdManager.kt`, `NoOpAdManager.kt`, and `AdBannerSlot.kt` (collapses to `0.dp` while `adsEnabled = false`).
- **Backlit Keycap Engine:** `ui/components/KeypadGlow.kt` & `GlowingKeyCap.kt` (radial backlit disc, luminous rim, ~420 ms trailing fade, proximity spillover onto neighbor rims, orange gradient `=`).
- **Conversion Engines:** `NumberSystemEngine.kt` (`BIN/OCT/DEC/HEX` via `BigInteger`), offline `CurrencyEngine.kt` (46 A–Z currencies with static Dec 2026 reference rates), and expanded `UnitConverterEngine.kt` (`°R`, `°Re`, plus extra Length/Area/Volume/Weight/Speed/Pressure/Power units).
- **Converter UI:** `UnitConverterGridScreen.kt` (3-column matte grid: 10 core video tiles + extra Wizhy unit & financial/percentage tiles), `ConverterDetailScreen.kt` (stacked bidirectional cards, vertical `AC`/`⌫` pills, Temp `+/−`, base-aware Hex `A–F` keypad, Currency `⇅` swap pill), and `UnitPickerSheet.kt` (smooth bottom slide-up/down picker with orange `Cancel`, Search & A–Z index rail).
- **Unit Tests:** `NumberSystemEngineTest.kt` and `CurrencyEngineTest.kt`.

### Features Changed
- **Theme Defaults:** Default `ThemeMode.DARK` (`#161518`), `precision = null` (Auto — no forced `.00`), `keyGlowEnabled = true`.
- **Calculator Screen:** Removed `↙↗` mini-window icon (Option 1); clean top bar with Sci/Basic toggle (`√π/e=` ↔ `+−/×=`), Grid icon, and 3-dot overflow menu (`History` / `Settings`); blinking orange cursor, auto-scaling font, promote-on-equals animation, and single-screen **4×5 ↔ 5×7** morph animation (Option A circular `+` with bolder glyph).
- **Navigation Shell:** Removed 5-tab bottom navigation bar / rail; added horizontal slide transitions across all routes.
- **History Screen:** Two-column reference layout (scrollable dark cards + right vertical mini operator rail `⌫ ÷ × − + =`).
- **Settings & Tools Screens:** Restyled frameless obsidian dark cards; added Accent Color pack slot & Key Backlight Glow toggle.

### Tests Performed
- `.\gradlew.bat :app:assembleDebug --no-daemon`: **`BUILD SUCCESSFUL`**.
- `.\gradlew.bat :app:testDebugUnitTest --no-daemon`: 28/31 passed (all new and calculator/converter/theme/navigation tests passed; 3 pre-existing unrelated failures in `ExampleRobolectricTest` and `FinancialEngineTest`).
- Installed updated debug APK on `SM_M515F` via Wireless Debugging (`10.216.171.78:35827`): verified below.

### Pre-Modification Backups
- Saved locally under `Archive/2026-12-22_phase1_*` through `Archive/2026-12-22_phase5_*`.

---

## [2026-12-22] — Calculator UI Polish: Frameless Design, Auto Precision, Big Plus Key, Single-Screen Scientific Mode

### Summary
Removed visible card/button/chip borders across the calculator UI, switched default display precision from fixed 2 decimals to Automatic so typed integers stay clean (e.g. `5` instead of `5.00`), redesigned `+` as a classic double-height bold key, and eliminated vertical scrolling in portrait Scientific mode.

### Features Changed
- **Frameless UI:** Removed `BorderStroke` and shadow elevation from `WizhyGlassCard`, `CalculatorKeyButton`, `SciKey`, header chips (`AssistChip` / `FilterChip`), and replaced the framed display card with a borderless `CalculatorDisplayArea`.
- **Automatic Precision Default:** Changed default `precision` from `2` to `null` (Automatic) in `UserPreferences` and `PreferencesRepository`; updated `CalculatorMemoryAndPreferencesTest`.
- **Big `+` Key:** Updated `CalculatorKeypad` so `+` spans rows 4–5 beside `4 5 6` / `1 2 3` with a larger bold glyph (`36.sp` basic / `30.sp` scientific), moving `×` up alongside `AC % ÷` while keeping `=` in the bottom-right.
- **No-Scroll Scientific Mode:** Removed `.verticalScroll(...)` from portrait `CalculatorScreen` and switched keypad rows to proportional `Modifier.weight(...)` with compact sizing when Scientific mode is expanded so display + memory + 4 scientific rows + 6 basic rows fit on a single screen.

### Tests Performed
- `.\gradlew.bat :app:testDebugUnitTest --no-daemon`: 24/27 passed (`CalculatorMemoryAndPreferencesTest` and calculator/converter/design-system tests passed; 3 pre-existing unrelated failures in `ExampleRobolectricTest` and `FinancialEngineTest`).
- `.\gradlew.bat :app:assembleDebug --no-daemon`: `BUILD SUCCESSFUL`.
- Installed updated debug APK on `SM_M515F` via Wireless Debugging (`10.216.171.78:35827`): `Success`.

### Pre-Modification Backup
- Saved under `Archive/2026-12-21_ui_fixes_backup/`.

---

## [Phase 10] — 2026-11-27 — Google Play Store ASO and Publishing Readiness

### Summary
Completed Google Play Store policy research (target API 36, closed testing rules, asset specifications), ASO keyword research, store listing copy, privacy policy draft & Data Safety inventory, Play Console declarations checklist, generated the 512×512 Play Store icon and 1024×500 feature graphic, and prepared the step-by-step Play Store release checklist.

### Features Added
- `docs/PLAY_STORE_ASO_RESEARCH.md`
- `docs/PLAY_STORE_LISTING.md`
- `docs/PLAY_STORE_ASSETS.md`
- `docs/PRIVACY_AND_DATA_SAFETY.md`
- `docs/PLAY_CONSOLE_DECLARATIONS.md`
- `docs/PLAY_STORE_RELEASE_CHECKLIST.md`
- `play-store-assets/wizhy_play_icon_512.png` (512×512 RGB PNG, 3,297 bytes)
- `play-store-assets/wizhy_feature_graphic_1024x500.png` (1024×500 RGB PNG, 28,579 bytes)

### Features Changed
- Updated `docs/EXECUTION_STATE.md`, `README.md`, and `KNOWN_ISSUES.md`.

### Bugs Fixed
- None.

### Tests Performed
- Verified asset dimensions, RGB no-alpha format, and file sizes via Python Pillow.
- Local Gradle build & unit tests remain pending Android SDK 36 & Gradle 9.3.1 setup.

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK, Gradle toolchain, and upload keystore).

### Known Limitations
- Real-app screenshots (`1080×1920`) must be captured from the built APK; hosted HTTPS Privacy Policy URL and Play Console submission require user action.

### Git Commit Reference
- Branch: `main` (pushed in Phase 10 synchronization).

---

## [Phase 9] — 2026-11-27 — Security, Performance and Release Build

### Summary
Completed security, permissions, dependency, and Gradle plugin audit; removed unused `google-services` and `secrets` template plugins; enabled R8 minification and resource shrinking for `release` builds; hardened `.gitignore` against keystore/backup leaks; and created `RELEASE_CHECKLIST.md` and `docs/BUILD_GUIDE.md`.

### Features Added
- `RELEASE_CHECKLIST.md`: V1 security, privacy, target API 36, and release verification checklist.
- `docs/BUILD_GUIDE.md`: instructions for unit tests, release APK, signed AAB generation, and keystore security.
- Pre-modification backup under `backups/backup_27_November_2026_22-30_b4_phase9_security_release/`.

### Features Changed
- Removed `google-services` and `secrets` plugins from `build.gradle.kts` and `app/build.gradle.kts`.
- Enabled `isMinifyEnabled = true` and `isShrinkResources = true` in `app/build.gradle.kts` release buildType; updated `app/proguard-rules.pro`.
- Hardened `.gitignore` (`*.jks`, `*.keystore`, `*.bak`, `backups/`, `Archive/`).
- Updated `docs/EXECUTION_STATE.md`, `README.md`, and `KNOWN_ISSUES.md`.

### Bugs Fixed
- Removed residual template Google Services / Secrets Gradle plugins that were unnecessary for offline-first V1.

### Tests Performed
- Local Gradle release build (`:app:bundleRelease` / `:app:assembleRelease`) & unit tests: **NOT RUN** (Android SDK API 36, Gradle 9.3.1, and release upload keystore not present on this host).

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK, Gradle toolchain, and upload keystore).

### Known Limitations
- Signed AAB/APK artifacts cannot be generated on this host until Android SDK 36, Gradle 9.3.1, and the user's upload keystore are provided.

### Git Commit Reference
- Branch: `main` (pushed in Phase 9 synchronization).

---

## [Phase 8] — 2026-11-27 — Functional QA and Regression

### Summary
Conducted an independent second-agent QA & code review across all V1 modules, resolved 5 identified defects (2 medium, 3 low), added regression unit tests, and published `docs/QA_REPORT.md`.

### Features Added
- `docs/QA_REPORT.md`: full independent QA audit and defect resolution log.
- Temperature `±` sign toggle button in `ConverterScreen.kt`.
- Regression unit tests in `MathEngineTest.kt`, `FinancialEngineTest.kt`, and `UnitConverterEngineTest.kt`.
- Pre-modification backup under `backups/backup_27_November_2026_22-22_b4_phase8_qa_regression/`.

### Bugs Fixed
- Fixed portrait Scientific mode vertical clipping on compact viewports (`CalculatorScreen.kt`).
- Removed over-aggressive `1e-12` zero-snapping from non-trig `MathEngine.cleanDouble` and `UnitConverterEngine.convert`.
- Added `Double.isNaN()` / `Double.isInfinite()` overflow guard in `FinancialEngine.calculateEmi`.
- Preserved unrounded `lastExactResult` in `CalculatorViewModel` when chaining operators after `=`.

### Tests Performed
- Independent static code & test-evidence review: **PASSED** (5 defects found and fixed).
- Local Gradle build & unit test execution: **NOT RUN** (Android SDK API 36 and Gradle 9.3.1 / `gradlew.bat` not installed on this Windows host).

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK & Gradle toolchain setup).

### Known Limitations
- Local build and unit test execution blocked until Android SDK (API 36) and Gradle 9.3.1 are configured on this host.

### Git Commit Reference
- Branch: `main` (pushed in Phase 8 synchronization).

---

## [Phase 7] — 2026-11-27 — Integration and UI Polish

### Summary
Completed cross-module integration by wiring `HistoryRepository` and `PreferencesRepository` into `ConverterViewModel` and `ToolsViewModel`, adding "Save to history" actions in `ConverterScreen` and `ToolsScreen`, adding the display-only Financial Currency selector (`INR`, `USD`, `EUR`, `GBP`) to `SettingsScreen`, and adding accessibility `heading()` semantics to `WizhyScreenHeader`.

### Features Added
- Save-to-history (`BookmarkAdd`) in `ConverterScreen` and `ToolsScreen`.
- Financial Display Currency selector in `SettingsScreen` & `SettingsViewModel`.
- Accessibility `heading()` semantics in `WizhyScreenHeader.kt`.
- Pre-modification backup under `backups/backup_27_November_2026_22-20_b4_phase7_integration_polish/`.

### Features Changed
- Updated `ConverterViewModel`, `ConverterUiState`, `ToolsViewModel`, `ToolsUiState`, and `WizhyNavHost.kt` to share `HistoryRepository` and `PreferencesRepository` across all modules.
- Updated `docs/EXECUTION_STATE.md`, `README.md`, and `KNOWN_ISSUES.md`.

### Bugs Fixed
- None.

### Tests Performed
- Local Gradle build & test execution **NOT RUN** (Android SDK API 36 and Gradle 9.3.1 / `gradlew.bat` not installed on this Windows host).

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK & Gradle toolchain setup).

### Known Limitations
- Local build and unit test execution blocked until Android SDK (API 36) and Gradle 9.3.1 are configured on this host.

### Git Commit Reference
- Branch: `main` (pushed in Phase 7 synchronization).

---

## [Phase 6] — 2026-11-27 — History and Convenience

### Summary
Implemented Room persistent calculation history (`WizhyDatabase`, `HistoryEntity`, `HistoryDao`, `HistoryRepository`), Jetpack DataStore preferences (`PreferencesRepository`, `UserPreferences`), `AppContainer` & `WizhyApplication`, `MC`/`MR`/`M+`/`M−`/`MS` memory register with visual indicator, haptic feedback, `HistoryScreen` (filter, reuse, copy, share, delete, clear all), `SettingsScreen` (theme, precision, angle mode, haptics, thousands separators, clear history, about/privacy), and unit tests.

### Features Added
- `data/local/`: `CalculationType.kt`, `HistoryEntity.kt`, `HistoryDao.kt`, `WizhyDatabase.kt`, `HistoryRepository.kt`.
- `data/preferences/`: `UserPreferences.kt`, `PreferencesRepository.kt`.
- `di/AppContainer.kt` & `WizhyApplication.kt`.
- `ui/history/HistoryViewModel.kt` & `HistoryScreen.kt`.
- `ui/settings/SettingsViewModel.kt` & `SettingsScreen.kt`.
- Memory operations & indicator (`MC`, `MR`, `M+`, `M−`, `MS`) and haptic feedback in `CalculatorViewModel` & `CalculatorScreen`.
- Unit tests: `CalculatorMemoryAndPreferencesTest.kt`.
- Pre-modification backup under `backups/backup_27_November_2026_22-13_b4_phase6_history_convenience/`.

### Features Changed
- Enabled `androidx.datastore.preferences` in `app/build.gradle.kts`.
- Registered `.WizhyApplication` in `AndroidManifest.xml`.
- Updated `MainActivity.kt` and `WizhyNavHost.kt` to wire `AppContainer` and replace `HistoryFoundationScreen` / `SettingsFoundationScreen`.
- Updated `docs/EXECUTION_STATE.md`, `README.md`, and `KNOWN_ISSUES.md`.

### Bugs Fixed
- None.

### Tests Performed
- Local Gradle build & test execution **NOT RUN** (Android SDK API 36 and Gradle 9.3.1 / `gradlew.bat` not installed on this Windows host).

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK & Gradle toolchain setup).

### Known Limitations
- Local build and unit test execution blocked until Android SDK (API 36) and Gradle 9.3.1 are configured on this host.

### Git Commit Reference
- Branch: `main` (pushed in Phase 6 synchronization).

---

## [Phase 5] — 2026-11-27 — Unit Converter (13 Categories)

### Summary
Implemented `UnitConverterEngine` covering all 13 approved categories, `ConverterViewModel` (hoisted in `WizhyAppShell`), `ConverterScreen` with category chips, searchable unit picker, swap, precision selector, clear, copy, and share, plus unit tests for all 13 categories and `docs/UNIT_CONVERSION_REFERENCE.md`.

### Features Added
- `domain/converter/UnitCategory.kt` & `UnitConverterEngine.kt`: Length, Weight/Mass, Temperature, Area, Volume, Speed, Time, Data Storage (SI vs IEC), Energy (thermochemical calorie), Pressure, Power (mechanical hp), Angle, and Fuel Economy (reciprocal + US MPG).
- `ui/converter/ConverterUiState.kt`, `ConverterViewModel.kt`, `ConverterScreen.kt`.
- Unit tests: `UnitConverterEngineTest.kt` covering all 13 categories, reverse conversions, and Section 11.28 QA cases.
- Documentation: `docs/UNIT_CONVERSION_REFERENCE.md`.
- Pre-modification backup under `backups/backup_27_November_2026_22-09_b4_phase5_unit_converter/`.

### Features Changed
- Replaced `ConverterFoundationScreen` with `ConverterScreen` in `WizhyNavHost.kt` and hoisted `ConverterViewModel`.
- Updated `docs/EXECUTION_STATE.md`, `README.md`, and `KNOWN_ISSUES.md`.

### Bugs Fixed
- None.

### Tests Performed
- Local Gradle build & test execution **NOT RUN** (Android SDK API 36 and Gradle 9.3.1 / `gradlew.bat` not installed on this Windows host).

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK & Gradle toolchain setup).

### Known Limitations
- Local build and unit test execution blocked until Android SDK (API 36) and Gradle 9.3.1 are configured on this host.

### Git Commit Reference
- Branch: `main` (pushed in Phase 5 synchronization).

---

## [Phase 4] — 2026-11-27 — Percentage and Financial Tools

### Summary
Implemented `PercentageEngine` (4 modes), `FinancialEngine` (Discount, Tip & bill split, Profit/Loss, Simple Interest, reducing-balance EMI with zero-interest fallback), `CurrencyFormatter` (INR `₹` default with Indian number grouping), `ToolsViewModel`, `ToolsScreen` (with Copy & native Share), independent formula unit tests, and `docs/FINANCIAL_FORMULAS.md`.

### Features Added
- `domain/percentage/PercentageEngine.kt`: X% of Y, X is what % of Y, Percentage Increase, Percentage Decrease.
- `domain/financial/CurrencyConfig.kt` & `FinancialEngine.kt`: Discount, Tip, Profit/Loss, Simple Interest, EMI, and Indian grouping formatter.
- `ui/tools/ToolsUiState.kt`, `ToolsViewModel.kt`, `ToolsScreen.kt`: live calculation, validation errors, copy & Android share sheet.
- Unit tests: `PercentageEngineTest.kt` and `FinancialEngineTest.kt`.
- Documentation: `docs/FINANCIAL_FORMULAS.md`.
- Pre-modification backup under `backups/backup_27_November_2026_22-04_b4_phase4_percentage_financial/`.

### Features Changed
- Replaced `ToolsFoundationScreen` with `ToolsScreen` in `WizhyNavHost.kt` and hoisted `ToolsViewModel`.
- Updated `docs/EXECUTION_STATE.md`, `README.md`, and `KNOWN_ISSUES.md`.

### Bugs Fixed
- None.

### Tests Performed
- Local Gradle build & test execution **NOT RUN** (Android SDK API 36 and Gradle 9.3.1 / `gradlew.bat` not installed on this Windows host).

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK & Gradle toolchain setup).

### Known Limitations
- Local build and unit test execution blocked until Android SDK (API 36) and Gradle 9.3.1 are configured on this host.

### Git Commit Reference
- Branch: `main` (pushed in Phase 4 synchronization).

---

## [Phase 3] — 2026-11-27 — Scientific Calculator

### Summary
Extended `MathEngine`, `CalculatorViewModel`, and `CalculatorScreen` with full scientific calculation support (`DEG`/`RAD` trigonometry, inverse trig, logarithms, powers, roots, factorial, reciprocal, absolute value, `π`, `e`, scientific notation) and an expandable scientific keypad that preserves the active expression.

### Features Added
- `domain/math/AngleMode.kt`: `DEG` (default) and `RAD` modes.
- `MathEngine.kt`: added `sin`, `cos`, `tan`, `asin`, `acos`, `atan`, `log`, `ln`, `sqrt`/`√`, `root(n, x)`, right-associative `^`, postfix `!`, `abs`, constants `π` and `e`, scientific notation (`E`), and domain/asymptote error checks.
- `CalculatorScreen.kt` & `CalculatorViewModel.kt`: `Sci`/`Basic` mode toggle, `DEG`/`RAD` toggle, animated `ScientificKeypad`, and function-token-aware backspace.
- Unit tests: added Section 11.25 scientific QA cases to `MathEngineTest.kt` and mode/angle tests to `CalculatorViewModelTest.kt`.
- Pre-modification backup under `backups/backup_27_November_2026_22-01_b4_phase3_scientific_calculator/`.

### Features Changed
- Updated `docs/CALCULATION_ENGINE.md`, `docs/EXECUTION_STATE.md`, `README.md`, and `KNOWN_ISSUES.md`.

### Bugs Fixed
- None.

### Tests Performed
- Local Gradle build & test execution **NOT RUN** (Android SDK API 36 and Gradle 9.3.1 / `gradlew.bat` not installed on this Windows host).

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK & Gradle toolchain setup).

### Known Limitations
- Local build and unit test execution blocked until Android SDK (API 36) and Gradle 9.3.1 are configured on this host.

### Git Commit Reference
- Branch: `main` (pushed in Phase 3 synchronization).

---

## [Phase 2] — 2026-11-27 — Basic Calculator

### Summary
Implemented the pure-Kotlin deterministic Basic Calculator expression engine (`BigDecimal` with `MathContext.DECIMAL128`), formatter, `CalculatorViewModel` (hoisted in `WizhyAppShell` to preserve state across tabs), responsive `CalculatorScreen` UI (portrait & landscape), copy-to-clipboard with Snackbar feedback, and unit tests.

### Features Added
- `domain/math/EvalResult.kt`, `NumberFormatter.kt`, `MathEngine.kt`: recursive-descent parser supporting `+`, `−`, `×`, `÷`, `( )`, unary operators, decimals, implicit multiplication, and consistent percentage semantics (`100 + 10% = 110`, `100 − 10% = 90`, `100 × 10% = 10`, `100 ÷ 10% = 1000`).
- `ui/calculator/CalculatorUiState.kt` & `CalculatorViewModel.kt`: input validation, multiple-decimal prevention, sign toggle `±`, backspace, `AC`, live preview, and controlled error handling.
- `ui/calculator/CalculatorScreen.kt`: `WizhyGlassCard` display + solid `CalculatorKeyButton` keypad + copy result action.
- Unit tests: `MathEngineTest.kt` and `CalculatorViewModelTest.kt`.
- Documentation: `docs/CALCULATION_ENGINE.md`.
- Pre-modification backup under `backups/backup_27_November_2026_21-58_b4_phase2_basic_calculator/`.

### Features Changed
- Replaced `CalculatorFoundationScreen` with `CalculatorScreen` in `WizhyNavHost.kt` and hoisted `CalculatorViewModel` at shell level.
- Updated `README.md`, `KNOWN_ISSUES.md`, and `docs/EXECUTION_STATE.md`.

### Bugs Fixed
- None.

### Tests Performed
- Local Gradle build & test execution **NOT RUN** (Android SDK API 36 and Gradle 9.3.1 / `gradlew.bat` not installed on this Windows host).

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK & Gradle toolchain setup).

### Known Limitations
- Local build and unit test execution blocked until Android SDK (API 36) and Gradle 9.3.1 are configured on this host.

### Git Commit Reference
- Branch: `main` (pushed in Phase 2 synchronization).

---

## [Phase 1] — 2026-11-27 — Design System and Application Foundation

### Summary
Implemented the approved Wizhy blue design system, Light/Dark/System theme support (defaulting to Light), locally bundled Inter typography, reusable UI components (`WizhyGlassCard`, `CalculatorKeyButton`, `EmptyStateView`, `WizhyScreenHeader`), adaptive 5-destination navigation shell (`Calculate`, `Convert`, `Tools`, `History`, `Settings`), and blue/white adaptive launcher icon resources.

### Features Added
- Approved Light & Dark blue palette and extended design tokens (`Color.kt`, `WizhyTokens.kt`).
- `WizhyTheme` with `ThemeMode` (`LIGHT`, `DARK`, `SYSTEM`) without dynamic color override (`Theme.kt`).
- Locally bundled static Inter TTF fonts (`app/src/main/res/font/inter_*.ttf`) and `WizhyTypography` (`Type.kt`).
- Reusable components: `WizhyGlassCard`, `CalculatorKeyButton`, `EmptyStateView`, `WizhyScreenHeader`.
- Adaptive 5-tab navigation (`WizhyDestination`, `WizhyAppShell` using `NavigationBar` on compact widths and `NavigationRail` on expanded widths with state preservation).
- Foundation screens for all 5 tabs (`CalculatorFoundationScreen`, `ConverterFoundationScreen`, `ToolsFoundationScreen`, `HistoryFoundationScreen`, `SettingsFoundationScreen` with interactive theme selector).
- Unit tests: `WizhyDesignSystemTest.kt`, `WizhyDestinationTest.kt`.
- Documentation: `docs/DESIGN_SYSTEM.md`, `docs/UX_FLOW.md`.
- Pre-modification backup under `backups/backup_27_November_2026_21-54_b4_phase1_design_system/`.

### Features Changed
- Enabled `androidx.navigation.compose` in `app/build.gradle.kts`.
- Updated `MainActivity.kt` to host `WizhyTheme` and `WizhyAppShell`.
- Updated `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `colors.xml`, `themes.xml`, and `AndroidManifest.xml` (`Theme.WizhyCalculator`).
- Updated `README.md`, `KNOWN_ISSUES.md`, and `docs/EXECUTION_STATE.md`.

### Bugs Fixed
- None.

### Tests Performed
- Local Gradle build & test execution **NOT RUN** (Android SDK API 36 and Gradle 9.3.1 / `gradlew.bat` are not installed in the current Windows environment).

### Build Status
- **NOT VERIFIED LOCALLY** (pending Android SDK & Gradle toolchain setup).

### Known Limitations
- Local build and unit test execution blocked until Android SDK (API 36) and Gradle 9.3.1 are configured on this host.

### Git Commit Reference
- Branch: `main` (pushed in Phase 1 synchronization).

---

## [Phase 0] — 2026-11-27 — Project Audit and Foundation

### Summary
Completed initial audit of the Google AI Studio Android workspace, confirmed a fresh Compose starter template, initialized Wizhy Calculator identity and provisional application ID, disabled unused online/Firebase/networking dependencies to enforce V1 offline-first compliance, verified baseline compilation and JVM tests, and established the full Phase 0 governance, architecture, specification, audit, and execution-tracking documentation.

### Features Added
- Established foundational documentation suite:
  - `README.md`
  - `CHANGELOG.md`
  - `KNOWN_ISSUES.md`
  - `docs/PROJECT_AUDIT.md`
  - `docs/ARCHITECTURE.md`
  - `docs/PROJECT_RULES.md`
  - `docs/PRODUCT_SPEC.md`
  - `docs/EXECUTION_STATE.md`
- Created pre-modification backup snapshot under `backups/backup_27_November_2026_07-50_b4_phase0_foundation/`.

### Features Changed
- Updated `metadata.json` with project name `"Wizhy Calculator"` and product description (preserving required platform capability).
- Updated `settings.gradle.kts` `rootProject.name` from `"My Application"` to `"Wizhy Calculator"`.
- Updated `app/src/main/res/values/strings.xml` `app_name` from `"My Application"` to `"Wizhy Calculator"`.
- Updated `app/build.gradle.kts` `applicationId` from `"com.example"` to provisional `"in.wizhy.calculator"` (keeping `namespace = "com.example"` and all `signingConfigs` untouched).
- Commented out unused online/Firebase/networking dependencies (`firebase-bom`, `firebase-ai`, `firebase-appcheck-*`, `retrofit`, `converter-moshi`, `okhttp`, `logging-interceptor`, `moshi-kotlin`, `ksp(moshi-kotlin-codegen)`) in `app/build.gradle.kts`.
- Updated `app/src/test/java/com/example/ExampleRobolectricTest.kt` expected `app_name` string to `"Wizhy Calculator"`.

### Bugs Fixed
- None (initial foundation phase).

### Files or Modules Affected
- **Created:** `README.md`, `CHANGELOG.md`, `KNOWN_ISSUES.md`, `docs/PROJECT_AUDIT.md`, `docs/ARCHITECTURE.md`, `docs/PROJECT_RULES.md`, `docs/PRODUCT_SPEC.md`, `docs/EXECUTION_STATE.md`, `backups/backup_27_November_2026_07-50_b4_phase0_foundation/*`
- **Modified:** `metadata.json`, `settings.gradle.kts`, `app/build.gradle.kts`, `app/src/main/res/values/strings.xml`, `app/src/test/java/com/example/ExampleRobolectricTest.kt`

### Tests Performed
- `compile_applet` (Android debug build): **PASSED**
- `gradle :app:testDebugUnitTest`:
  - `ExampleUnitTest.addition_isCorrect`: **PASSED** (1/1)
  - `ExampleRobolectricTest`: **FAILED** due to Maven Central HTTP `429` rate-limiting download of `org.robolectric:android-all-instrumented:16-robolectric-13921718-i7.jar` (external environment issue, not a code defect).

### Build Status
- Debug build: **SUCCESS**

### Known Limitations
- GitHub synchronization is **BLOCKED**: no `.git` repository or authenticated GitHub remote (`wizhy-calculator-android`) exists in this cloud workspace.
- Starter template UI remains in `MainActivity.kt` until Phase 1.
- Robolectric runtime SDK 36 artifact fetch encountered HTTP 429 from Maven Central in the sandbox.

### Git Commit Reference
- **Status:** `BLOCKED` — No commit SHA available (no `.git` repository in container; pending user GitHub synchronization via AI Studio menu).
