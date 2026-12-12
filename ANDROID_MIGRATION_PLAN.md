# Android migration plan

## Goal and scope

The requested end state is an Android app that starts and runs Minecraft Java
gameplay while preserving compatible OneClient launcher behavior. Repository
inspection shows the existing product is a Rust desktop launcher; it contains
no game-side client, HUD, gameplay controls, or Minecraft implementation.
Therefore this plan treats the Android game runtime as a separately verified
platform foundation and the current Java module as a prototype, not the
completed product.

## Stages

| Stage | Work | Exit criteria | State |
| --- | --- | --- | --- |
| 0. Repository audit | Establish languages, entry points, dependency/platform boundaries, routes, launcher/game distinction, licenses and test commands. | Feature matrix covers route groups and platform-bound features. | Completed for source-level inventory; dependency/license audit remains partial. |
| 1. Android foundation | Isolated Java/XML Gradle module, lifecycle-aware native navigation, permissions and device-local preferences. | Android Gradle build and install succeed; no desktop source regression. | Implemented as prototype; Gradle/APK verification blocked. |
| 2. Runtime selection | Pin and inspect Amethyst/Android runtime revision, source tree, submodules, build instructions, supported ABIs, rendering backends, and all redistribution obligations. | Reproducible ARM64 build; verified runtime/version/GPU matrix and legal review. | Candidate remote HEAD is `v3_openjdk` commit `9423d6054115767b56de7ed0b83ed18fc1eba3c2`; source/submodules/license/build remain unaudited and unavailable in this run. |
| 3. Product/runtime adapter | Integrate the Android runtime behind an adapter; preserve its lifecycle, input, graphics/audio, logs and process state. | Actual Minecraft version launches and closes on ARM64 without desktop process APIs. | Not started; requires verified upstream source/build environment. |
| 4. Launcher feature migration | Port accounts, version/profile management, content workflows and settings one feature at a time; share only proven platform-neutral logic. | Feature-matrix rows have implementation and tests; no fake menu parity. | Not started beyond read-only Modrinth search and companion preferences. |
| 5. Mobile gameplay UX | Implement customizable multi-touch controls, HUD and controller/keyboard input on top of a verified runtime. | Simultaneous input and actual gameplay actions verified on device. | Not started; no game/input runtime integration. |
| 6. Multiplayer/mod compatibility | Verify supported server connections, selected loaders/mods, resource packs, configuration and failure handling. | Actual network tests and a version/device/mod compatibility matrix. | Not started. |
| 7. Security/licensing | Audit OAuth registration, token storage, API keys, imported files, native components and source notices. | Security review and complete third-party license/notice inventory. | Partial; no OAuth registration supplied; license inventory incomplete. |
| 8. QA and performance | Unit, integration, lifecycle, device, memory/thermal/frame-pacing and regression checks. | Repeatable tests and measured device results; APK installs and launches. | Blocked: Gradle and ADB are absent; no Android device access. |
| 9. Release | Produce signed/reproducible APK through approved release process; verify package/notice contents. | Installable tested APK, build docs, notices and release test report. | Not started. |

## Implementation rules

1. Keep the existing desktop Cargo workspace and license intact.
2. Do not copy game assets or a private API secret into Android.
3. Do not implement Microsoft login until a supported Android OAuth app/link
   registration and secure token storage are available.
4. Do not expose a game-launch button until a runtime adapter really launches
   and monitors a game.
5. Separate runtime compatibility claims by Minecraft version, Android ABI,
   renderer and tested device.
6. Track status as `IMPLEMENTED` separately from `TESTED` and `VERIFIED`.

## Immediate prerequisites

- Approved Android Studio/SDK/Gradle toolchain and ADB-connected emulator or
  ARM64 physical device.
- A pinned, accessible Amethyst source revision and its full recursive
  submodules.
- Verified license notices for runtime binaries/native dependencies, especially
  any components described upstream as unknown or restricted.
- Android identity-provider app registration and redirect/app-link policy.
- A product decision for which actual OneClient launcher features and mod
  content should be supported on mobile.
