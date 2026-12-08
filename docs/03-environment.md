# Lab environment

Recorded on: 2026-12-08 by Zouhair. Each member should check that their setup matches, or note the differences.

## Source version
| Item | Value |
|---|---|
| Upstream repo | https://github.com/t0thkr1s/allsafe |
| Commit audited (tag `v0-baseline`) | c7329155cbbd0a2079a48bbfcaa23a6666899ee9 |
| `main` at time of recording | 8b19f0f0ee37a0a818ebb343b1cd73ddf304c180 (3 commits after the baseline, project setup and documentation) |
| Licence | `LICENSE` in the audited commit (`v0-baseline`) is the Apache License 2.0. Upstream README mention |
| Package name | `infosecadventures.allsafe` (confirmed: `namespace` and `applicationId` in `app/build.gradle`) |

## Host
| Item | Value |
|---|---|
| OS | Windows 11 Pro, build 10.0.26200 (amd64) |
| Android Studio |  |
| JDK running Gradle (`JAVA_HOME`) | Eclipse Temurin 18.0.2.1, `C:\Program Files\Eclipse Adoptium\jdk-18.0.2.101-hotspot` |
| JDK for the compile toolchain | 18 (required by the project: `jvmTarget = "18"`, same JDK as above) |
| Gradle (wrapper) | 8.11.1 |
| Kotlin Gradle plugin (project) | 2.1.20 |
| Android Gradle Plugin | Android Gradle Plugin | 8.9.0 |
| compileSdk / minSdk / targetSdk | 35 / 23 / 35 |
| adb | 1.0.41, platform-tools 37.0.1-15733141 |

## Emulator
| Item | Value |
|---|---|
| AVD / system image | TODO: AVD name from Device Manager (model reported: `sdk_gphone_x86`) |
| Android version / API | Android 11 / API 30 |
| ABI | x86 (32-bit). If Frida is used later, the x86 server build is needed, not x86_64. |

## Analysis tools
| Tool | Version | Use |
|---|---|---|
| MobSF (Docker) | TODO: Docker tag after the first pull | Static scan before and after |
| JADX / apktool | to fill when installed | Code and manifest review |
| Frida / objection (optional) | to fill when installed | Dynamic tests |
| Burp / mitmproxy (optional) | to fill when installed | Network |

