# Android migration progress

Statuses are requirement-specific. `IMPLEMENTED` does not mean tested; no item
is marked `VERIFIED` without build/device evidence.

| Requirement | Current implementation | Status | Test status | Known problems / next step | Sources |
| --- | --- | --- | --- | --- | --- |
| Preserve original desktop client | Android is a separate `android-app/` Gradle project; Cargo files untouched | IMPLEMENTED | `git diff --check` passed | Ensure future runtime integration remains isolated | `Cargo.toml`, `android-app/` |
| Identify repository nature | Rust desktop Minecraft launcher; no game-side code discovered | TESTED | Source audit of root/package manifests, routes, auth, Java/game launch and platform APIs | Full dependency/license audit remains open | `Cargo.toml`, `packages/oneclient_app/src/routes.rs`, `packages/oneclient_core/src/game/launch.rs` |
| Native Android Java/XML UI | Activity, XML layout, framework widgets; home/explore/features/settings | IMPLEMENTED | All 4 XML files parse; Android build unavailable | Must compile and exercise on Android | `android-app/app/src/main/` |
| Native lifecycle and navigation | Saved screen/query; Back to Home; search canceled on destroy; `adjustResize` | IMPLEMENTED | Not run on device | Rotation/background-resume behavior remains untested | `MainActivity.java`, `activity_main.xml` |
| Local app preferences | Dark appearance and adjustable 48–72 dp button minimum height | IMPLEMENTED | JUnit test written, not run | Test using Gradle and verify visually/touch on device | `MainActivity.java`, `MainActivityTest.java` |
| Public content discovery | Modrinth search, bounded response, timeout, background executor, validated project links | IMPLEMENTED | Helper compiled with JDK; live API request failed because DNS could not resolve `api.modrinth.com`; no device test | Network response and API policy remain unverified at runtime | `MainActivity.java`, `ModrinthProject.java` |
| Original account/authentication | No Android flow or account storage | BLOCKED | Not run | Android OAuth app/link registration and secure storage design required | `oneclient_auth/src/msa.rs`, `service.rs` |
| Minecraft runtime/gameplay | No Android runtime, renderer or game launch integrated | BLOCKED | `git ls-remote` identified candidate `v3_openjdk` commit `9423d6054115767b56de7ed0b83ed18fc1eba3c2`; source/submodules not retrieved | Amethyst source/build, ABI/GPU and gameplay verification required | `oneclient_java/src/`, `oneclient_core/src/game/launch.rs`, `ANDROID_ARCHITECTURE.md` |
| Instances/content installation | Read-only search only | BLOCKED | Not run | Android storage/runtime schema and integration tests required | `oneclient_core/src/clusters/`, `oneclient_content/src/` |
| Touch gameplay controls and HUD | No gameplay source/runtime input adapter | NOT STARTED | Not applicable yet | Requires running game and touch/input APIs | No gameplay/HUD source found |
| Multiplayer/mod-loader support | Not implemented | NOT STARTED | Not run | Must test runtime, versions, loaders, servers and devices | No Android game runtime |
| Android build / debug APK | No APK generated | BLOCKED | `gradle -p android-app testDebugUnitTest` -> `gradle: command not found` | Approved Gradle/SDK needed | `android-app/` |
| Emulator/physical QA | No emulator/device attached | BLOCKED | `adb devices -l` -> `adb: command not found` | ADB and Android test target needed | Environment |
| Third-party license audit | High-level list documented; no Amethyst binaries imported | IN PROGRESS | No automated license report | Verify exact source revision and transitive native licenses | `THIRD_PARTY_LICENSES.md` |
| Security review | HTTPS fixed endpoints, no credentials, result-link validation | IN PROGRESS | Code-path review only | Full review and device/network tests remain | `MainActivity.java`, `ModrinthProject.java` |
