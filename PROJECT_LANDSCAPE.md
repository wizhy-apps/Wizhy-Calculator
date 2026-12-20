# Project Landscape — Wizhy Calculator

> **Common Rules:** Always follow `.agents/rules/PROJECT_COMMON_RULES.md` (auto-synced from `4. Apps/PROJECT_COMMON_RULES.md`). This file holds **only Wizhy Calculator–specific** rules, architecture map, and branding.

---

## 1. App Identity
| Field | Value |
| :--- | :--- |
| **App Name** | Wizhy Calculator |
| **Application ID / Namespace** | `in.wizhy.calculator` (source namespace currently `com.example`) |
| **GitHub Repository** | `https://github.com/wizhy-studio/Wizhy-Calculator` |
| **Active Branch** | `main` |
| **Version / SDKs** | `1.0` • `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36` |
| **Status** | In Progress |

---

## 2. App-Specific Rules & Branding
- **Project Rules:** Also respect domain-specific calculator guidelines in `docs/PROJECT_RULES.md` (where they don't conflict with `PROJECT_COMMON_RULES.md`).
- **Calculation Precision:** Keep core math/financial/unit-conversion formulas deterministic and unit-tested per `docs/CALCULATION_ENGINE.md`, `docs/FINANCIAL_FORMULAS.md`, and `docs/UNIT_CONVERSION_REFERENCE.md`.
- **Launcher Icon / Logo:** Follows the global WebP 12-asset rule in `PROJECT_COMMON_RULES.md`. Keep app-specific branding in `docs/DESIGN_SYSTEM.md`.

---

## 3. Repository & Package Map
Source root: `app/src/main/java/com/example/`

| Package | Responsibility |
| :--- | :--- |
| `di/` | Dependency injection setup |
| `data/` | `local/`, `preferences/`, `repository/` (history, settings) |
| `domain/` | Calculation engine, converters, financial formulas |
| `ui/` | Compose calculator screens, keypads, theme |

---

## 4. Build & Test Commands
```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

---

## 5. Docs Pointer
- **Change History:** `CHANGELOG.md` (read top entries first)
- **Deep Docs (read only when needed):** `README.md`, `KNOWN_ISSUES.md`, `RELEASE_CHECKLIST.md`, `docs/ARCHITECTURE.md`, `docs/PROJECT_RULES.md`, `docs/CALCULATION_ENGINE.md`, `docs/FINANCIAL_FORMULAS.md`, `docs/UNIT_CONVERSION_REFERENCE.md`, `docs/DESIGN_SYSTEM.md`, `docs/UX_FLOW.md`, `docs/PRODUCT_SPEC.md`, `docs/QA_REPORT.md`, `docs/PLAY_STORE_RELEASE_CHECKLIST.md`
