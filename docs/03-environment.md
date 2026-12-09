# Lab environment

Recorded on: 2026-12-08 by Zouhair Guertaoui (M4). Each member should check that their setup matches, or note the differences.

## Source version
| Item | Value |
|---|---|
| Upstream repo | https://github.com/t0thkr1s/allsafe |
| Commit audited (tag `v0-baseline`) | c7329155cbbd0a2079a48bbfcaa23a6666899ee9 |
| `main` at time of recording | 8b19f0f0ee37a0a818ebb343b1cd73ddf304c180 (3 commits after the baseline: project setup and documentation, no change in `app/`) |
| Licence | The `LICENSE` file in the audited commit is the Apache License 2.0. A variant of the project (`allsafe-android`) displays a GPLv3 badge. To confirm with the supervisor before any redistribution. |
| Package name | `infosecadventures.allsafe` (confirmed: `namespace` and `applicationId` in `app/build.gradle`) |

## Host
| Item | Value |
|---|---|
| OS | Windows 11 Pro, build 10.0.26200 (amd64) |
| Android Studio | TODO: version from Help → About |
| JDK running Gradle (`JAVA_HOME`) | Eclipse Temurin 18.0.2.1, `C:\Program Files\Eclipse Adoptium\jdk-18.0.2.101-hotspot` |
| JDK for the compile toolchain | 18 (required by the project: `jvmTarget = "18"`, same JDK as above) |
| Gradle (wrapper) | 8.11.1 |
| Android Gradle Plugin | 8.9.0 |
| Kotlin Gradle plugin (project) | 2.1.20 |
| compileSdk / minSdk / targetSdk | 35 / 23 / 35 |
| adb | 1.0.41, platform-tools 37.0.1-15733141 |
| Analysis tools used | JADX (code review), Android Studio Logcat (dynamic observation) |

## Emulator
| Item | Value |
|---|---|
| AVD / system image | TODO: AVD name from Device Manager (model reported: `sdk_gphone_x86`) |
| Android version / API | Android 11 / API 30 |
| ABI | x86 (32-bit). If Frida is used later, the x86 server build is needed, not x86_64. |

## Optional tools
| Tool | Status |
|---|---|
| MobSF (Docker) | Optional, not run yet. Docker Desktop must be running first. |
| Frida / objection | Optional, not installed. |
| Burp / mitmproxy | Optional, only if a network scenario is selected. |

## Known setup issues and fixes
- **Build error "Cannot find a Java installation ... languageVersion=18"**: the project requires a JDK 18 toolchain and none was installed.
  - Fix used: installed Eclipse Temurin 18.0.2.1 and set `JAVA_HOME` to it, so Gradle runs on JDK 18 and finds it for compiling.
- **Android Studio's bundled JDK (25.0.4)** is newer than the Java versions Gradle 8.11.1 supports. Keep `JAVA_HOME` on JDK 18 for command-line builds.
- **`java` not recognised in PowerShell**: `JAVA_HOME` and `PATH` were not set. Set them at user level (`JAVA_HOME` to the JDK 18 folder, `PATH` including `%JAVA_HOME%\bin`).
- **"SDK location not found" in a new worktree**: `local.properties` is gitignored, so a fresh checkout has none. Create it with `sdk.dir=C:/Users/<user>/AppData/Local/Android/Sdk` or set `ANDROID_HOME`.
- **`git push` rejected on `main`** (the remote has commits you don't have): use `git pull --rebase --autostash origin main`, then push. Never force-push.
- **Docker not running** (error mentioning `dockerDesktopLinuxEngine`): start Docker Desktop before running MobSF.
- **README overwritten by the project scaffold**: the original Allsafe README is still available from the tag (`git show v0-baseline:README.md`).
