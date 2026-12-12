# Android migration plan and status

## Repository findings

The existing application is **not a Java PC client**. It is the GPL-3.0-only
OneClient desktop Minecraft launcher, implemented as a Rust 2024 Cargo
workspace. The `oneclient_app` package uses Freya, winit and Skia; shared
workspace packages provide Microsoft/Minecraft authentication, Java runtime
discovery and installation, Minecraft provisioning and launch, account and
instance storage, networking, sync, and content integrations. The Android
project in `android-app/` is a separate Java/Gradle application and does not
modify or replace those packages.

The desktop code depends on OS processes, desktop Java runtimes, native game
libraries, window management, system file pickers, filesystem watchers,
clipboard access, system tray/IPC, and platform-specific file and process
operations. The native Rust dependency graph is not directly consumable from a
Java Android module. In particular, its Microsoft login flow starts a local
loopback HTTP listener, while Android authentication needs a supported browser
redirect/app-link flow and a correctly registered OAuth client. No Android OAuth
registration or compatible native runtime is present in this repository.

## Migration plan

1. **Inventory the source of truth:** inspect the Cargo workspace, desktop entry
   point, route tree, settings, authentication, Java/game launch code, platform
   APIs, and existing tests. Preserve the desktop implementation and GPL
   license.
2. **Establish Android boundaries:** create an isolated Java Android app using
   Gradle, XML resources, framework UI and lifecycle APIs. Do not bind the
   desktop Rust/Freya application to Android or embed it in a WebView.
3. **Port safe, independently supportable mobile behavior:** build a touch-first
   native companion with feature/status navigation, persisted presentation
   preferences, accessible controls, and safe HTTPS links to the existing
   project resources. Do not collect credentials or claim desktop features are
   available.
4. **Document every original feature area:** record the source screens and the
   Android status, including unsupported platform behavior and deferred work.
5. **Verify honestly:** run Android Gradle build/unit checks and device/emulator
   interaction tests when the required SDK and devices are available. Never
   mark an unbuilt feature as working.

## Feature inventory and Android disposition

| Existing feature / source area | Android disposition |
| --- | --- |
| Startup, relocation, onboarding (welcome, data location, terms, launcher migration, language, account, preferences, bundles, summary) | Not ported. Desktop onboarding depends on OS paths, imports, and launcher provisioning. Android companion has its own native entry screen; it does not migrate desktop data. |
| Home, recent activity, instance/cluster picker | Not ported. No Android-compatible instance store or backend contract is supplied. |
| Create, import, edit, copy, export, delete, reset instances | Not ported. Desktop directory selection and filesystem layout cannot be reused as Android storage. |
| Content browser, packages, modpacks, worlds, downloads, update prompts | Partial: the Android companion searches the public Modrinth API and opens validated project URLs. It does not download or install packages, and the desktop workflows remain tied to the launcher data store and provisioning code. |
| Cluster/game screens: overview, mods, shaders, textures, worlds, datapacks, Litematica, screenshots, logs and process logs | Not ported. They operate on desktop game files and/or a running desktop game process. |
| Java runtime detection, installation, selection and game launch | Not ported. Desktop Java installation and game launch use native executable processes and desktop Minecraft libraries. Android support for this combination is not established by this codebase. |
| Microsoft/Minecraft account login, refresh, account switching and profile data | Not ported. Existing OAuth completion relies on a loopback listener and existing secure account store; there is no Android redirect registration/configuration here. No tokens are stored by this companion. |
| Accounts, Minecraft, Java, launcher, storage, APIs, language, appearance/theme, developer and changelog settings | Only companion appearance and tap-target-size preferences are implemented locally. The other desktop settings are not represented as working Android settings. |
| Wardrobe, cosmetics and player rendering | Not ported. Uses the desktop `plusrenderer`/Skia rendering stack. |
| Analytics, stats, chat, invites, notifications, sharing/sync and cloud integrations | Not ported. Existing functionality relies on desktop state, services and/or native windows; no Android-compatible API/auth contract is identified. |
| Debugging, crash dialogs, logs, clipboard, file dialogs, screenshots and file watching | Not ported. These use desktop window, filesystem, clipboard, process and watcher APIs. Android system equivalents require feature-specific implementations and permissions. |
| Desktop keyboard shortcuts: Ctrl/Cmd+, for Settings; Ctrl/Cmd+F/K/L for search | Companion screens use native tap navigation. No game or launcher global shortcuts are provided. Search shortcuts have no companion equivalent because the companion has no searchable desktop content. |
| Mouse, hover, context-menu and drag/drop behavior | The launcher is not the Minecraft game and these are not gameplay controls. The companion uses standard Android taps, scrolling and touch-sized controls; no touch overlay or in-game control editor is claimed. |

This table covers the app route groups and platform integrations discovered in
`packages/oneclient_app/src/routes.rs`, `packages/oneclient_app/src/view/`,
`packages/oneclient_app/src/keyboard_shortcuts.rs`, and
`packages/oneclient_app/src/platform.rs`. The source contains many nested dialogs
and individual instance/content workflows; each remains desktop-only until it
has a separately designed and tested Android implementation.

## Dependency and compatibility assessment

The Android app uses Android framework `Activity`, `Intent`, `SharedPreferences`,
standard widgets, XML resources, and `HttpURLConnection`. Its read-only content
search uses the public Modrinth v2 endpoint already used by the desktop
`oneclient_content` provider; it sends a descriptive User-Agent and does not
send account credentials or API keys. Search terms are sent to Modrinth over
HTTPS. The root Cargo workspace uses Rust crates (including Freya, winit, Skia,
Tokio, reqwest, SQLx, native Java process management, and platform-specific
Windows/Linux/macOS crates); these are not Android Java dependencies and are
not copied into the app. No license files or original desktop source are
removed. The repository's existing `LICENSE` declares GPL-3.0-only; the Android
module remains in the same repository/license context.

## Current status and verification limits

The Android module is a **native companion prototype**, not a complete port of
OneClient. It implements native navigation, local presentation preferences,
read-only Modrinth search, and validated external project links. The Minecraft
launcher, login, management, package installation and integrations listed as
not ported remain incomplete; no complete mobile-native experience or parity
claim is made.

The Android XML resources parsed successfully and `git diff --check` passed.
The requested `gradle -p android-app testDebugUnitTest` attempt stopped with
`gradle: command not found`; `adb devices -l` stopped with `adb: command not
found`. Consequently the Gradle build, JVM unit tests, APK generation, emulator
checks, and physical-device checks have not run. The included preference-bounds
and project-link validation tests are unexecuted. Gradle/JDK-compatible Android
build tools and an emulator or device with ADB are required before release
verification.

## Concrete blockers to full parity

- The repository has no Android app registration, client configuration, or
  redirect URI for the desktop Microsoft OAuth flow. That flow uses a local
  loopback listener; an Android browser/app-link implementation cannot be
  activated without a supported registration and must not reuse or embed a
  desktop client secret.
- The launcher provisions desktop Java and starts Minecraft with desktop
  native libraries and OS processes. The Android project has no compatible
  runtime integration or verified Android game renderer, so it does not claim
  to launch the game.
- Existing instance, account and content-management operations depend on the
  desktop local database, filesystem layout and authenticated launcher state.
  The companion has no mobile-compatible shared service contract for syncing
  or mutating that state.
- No Gradle executable or ADB executable is installed in the current
  environment. Thus source-level checks cannot substitute for a successful
  Gradle build or device testing.
