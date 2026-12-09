# Go / No-Go (48 h)

Last updated: 2026-12-08

| # | Check | Criterion | Result |
|---|-------|-----------|--------|
| 1 | Repo clones and builds (`./gradlew assembleDebug`) or APK installs | Essential | OK with JDK 18 (Gradle 8.11.1, AGP 8.9.0). Each new worktree needs its own `local.properties` with `sdk.dir`. |
| 2 | App starts on the emulator | Essential | OK: Android 11 (API 30), x86 emulator. |
| 3 | At least 3 findings reproducible (5 targeted, 4 MASVS categories) | Essential | In progress: F06 (Insecure Logging) confirmed on 2026-12-08. Other findings pending their owners. |
| 4 | Source code needed for the fixes is accessible | Essential | OK: source in the repository, plus JADX for decompiled review. |
| 5 | Licence and conditions of use checked | Essential | `LICENSE` of the audited commit (`v0-baseline`) is the Apache License 2.0. A variant of the project (`allsafe-android`) displays a GPLv3 badge. To confirm with the supervisor before any redistribution. |
| 6 | MobSF produces a usable report | Desirable | Optional, not run yet (Docker Desktop must be started first). |

## Decision
**Provisional GO.** It becomes final when at least three findings are confirmed and reproducible.

Fallback if No-Go: InsecureShop, OVAA or InsecureBankv2, with the same methodology and report structure.
