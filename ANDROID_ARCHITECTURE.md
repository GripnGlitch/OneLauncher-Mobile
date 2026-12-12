# Android architecture decision

## What this repository actually contains

This repository is OneClient, a Rust 2024 desktop **Minecraft launcher**, not a
Minecraft game implementation or client-side mod. The application entry point
is `packages/oneclient_app/src/main.rs`; the Freya/winit UI routes are in
`packages/oneclient_app/src/routes.rs`. Its Rust crates resolve accounts,
install desktop Java, provision Minecraft files and launch a Java process:
`packages/oneclient_auth`, `packages/oneclient_java`, `packages/oneclient_core`,
and `packages/oneclient_content`. There is no game renderer, in-game client
mod, game HUD, gameplay input pipeline, Minecraft source tree, Android runtime,
NDK build, or Android OAuth registration in this checkout.

The desktop launch path uses `tokio::process::Command` and platform-specific
process/native operations. The desktop UI depends on Freya/winit/Skia. These
are not Android-ready Java modules. A Rust JNI wrapper around those crates
would not convert desktop windowing, executable Java management, native
libraries, filesystem assumptions, and Minecraft rendering into Android
capabilities.

## Runtime investigation

The official [AngelAuraMC/Amethyst-Android repository](https://github.com/AngelAuraMC/Amethyst-Android)
describes itself as an Android/iOS Minecraft Java launcher based on
PojavLauncher. Its published README advertises mobile OpenJDK 8/17/21 builds
for ARM64 (among other ABIs), Minecraft version installation support, LWJGL
OpenGL, OpenAL, and rewritten controls. This establishes that an Android
runtime foundation exists; it does **not** establish compatibility with
OneClient's desktop launcher or arbitrary desktop mods.

Remote Git metadata reported `HEAD -> v3_openjdk` at
[`9423d6054115767b56de7ed0b83ed18fc1eba3c2`](https://github.com/AngelAuraMC/Amethyst-Android/commit/9423d6054115767b56de7ed0b83ed18fc1eba3c2).
The source itself and recursive submodules were not retrieved, so the hash is a
candidate revision, not an integrated or audited runtime.

The [PojavLauncher repository](https://github.com/PojavLauncherTeam/PojavLauncher)
reports that it was archived on 2025-09-23 and points users to Amethyst as its
successor. Public Amethyst README material lists GL4ES, MobileGlues, ANGLE,
OpenJDK, LWJGL/LWJGLX, Mesa, and OpenAL-related components, but component
versions, device/GPU matrices, exact current backend selection, and all
redistribution terms have not been independently verified here. No runtime
source, submodule, binary, or native library has been copied into this
repository.

Research references:

- [AngelAuraMC/Amethyst-Android](https://github.com/AngelAuraMC/Amethyst-Android)
- [Lapis-ORG Amethyst fork surfaced by repository search](https://github.com/Lapis-ORG/Amethyst-Android)
- [PojavLauncher archive](https://github.com/PojavLauncherTeam/PojavLauncher)
- [Amethyst repository search result including its README component/license list](https://github.com/Lapis-ORG/Amethyst-Android/blob/v3_openjdk/README.md)

The named fork was not independently inspected from source during this task.
Do not treat search-result claims as a substitute for checking the exact commit,
submodules, licenses, and build outputs before adopting it.

## Options considered

| Option | Benefits | Costs / risks | Assessment |
| --- | --- | --- | --- |
| A. Add Amethyst components to the existing Cargo app | Potentially reuses Android runtime work | The current root is a desktop Rust/Freya app, not an Android Gradle app; native runtime, UI, lifecycle, and license obligations would still need integration. No integration seam or compatible build is present. | Reject as the initial implementation path. |
| B. Build an Android app on Amethyst's Android runtime | Starts from an Android-capable JVM/graphics/input stack; directly addresses the hardest Minecraft-on-Android runtime work. | Upstream/API stability, build and redistribution terms, and OneClient compatibility must be verified; runtime support does not port launcher features. | Preferred runtime foundation after verification. |
| C. Maintain an Android fork of Amethyst/Pojav | Maximum freedom to integrate mobile-specific runtime changes. | Highest ongoing merge, security, native ABI, and licensing burden. Pojav is archived; Amethyst's current maintainership/branch must be pinned. | Use only if required runtime integration cannot be maintained as an adapter. |
| D. Hybrid Android app + existing runtime + selected original logic | Keeps desktop source intact, uses an Android-native interface/runtime, and can share only logic with a proven platform-neutral boundary. | Requires explicit Java/native boundaries and compatibility tests; Rust launcher state cannot simply be shared with a separate runtime. | Recommended target architecture. |

## Decision and component boundaries

The recommended product architecture is **D**, with **B** as the runtime
foundation: a separate Android Java/XML application, an Android-compatible
Minecraft runtime integration, and carefully selected reusable OneClient
business logic only after its platform assumptions and API have been proven.
The existing PC launcher remains untouched and independently buildable.

The current `android-app/` is only an early native companion / integration
probe. It has not integrated Amethyst or Pojav and is not a Minecraft runtime.
Do not label it as a Minecraft client or as the selected architecture being
implemented.

Potential future interfaces:

- Java Android Activity/navigation/storage/permissions own app lifecycle and
  mobile UI.
- A runtime adapter owns Java runtime selection, version installation,
  graphics/input/native-library setup, game lifecycle, and runtime logs.
- A OneClient adapter may reuse only platform-neutral models/algorithms. Any
  Rust JNI library must be separately audited for Android target support and
  must not expose desktop process/window APIs.
- Android storage APIs own user-selected import/export access. Do not assume
  desktop paths, symlinks, file watchers, or unrestricted storage.
- Authentication must use a supported Android browser/app-link OAuth flow
  registered with the identity provider. The existing loopback flow must not
  be copied into an Android app without an approved redirect/client setup.

## Unresolved runtime decisions

Before any gameplay claim, verify a pinned upstream revision and a real
ARM64-device build for at least one supported Minecraft version, a graphics
backend/GPU combination, input lifecycle, audio, crash reporting, and
multiplayer. Confirm whether GL4ES, MobileGlues, ANGLE, or another backend is
actually used and under what device conditions. Confirm loader/mod compatibility
from tested examples; do not generalize from runtime support alone.
