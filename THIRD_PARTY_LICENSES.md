# Third-party license and component audit

This is a preliminary source-level inventory, not a complete legal opinion or a
generated transitive-dependency report. No external runtime source, native
binary, game asset, font, or logo has been copied into `android-app/`.

## Existing repository

| Component | Evidence | License / handling |
| --- | --- | --- |
| OneClient workspace | Root `Cargo.toml` sets `license = "GPL-3.0-only"`; root `LICENSE` is present | Preserve notices and applicable GPL-3.0-only source/distribution obligations. The desktop project and license were not replaced. |
| Rust workspace dependencies | `Cargo.toml`, package manifests, `Cargo.lock` | The Android app does not link these crates. A full direct/transitive license inventory has not been generated; use the project’s approved license tooling before redistributing additional binaries. |
| Android platform APIs | Android SDK APIs used by the app | No third-party Android runtime library is added. SDK terms apply to the build environment. |
| JUnit | `android-app/app/build.gradle`, test source only | JUnit 4.13.2 is a test-only Maven dependency; confirm the published artifact/license notice as part of release dependency reporting. It is not packaged into the app. |
| Modrinth API | Public read-only search endpoint; not a bundled library | API use and returned project metadata remain subject to Modrinth service/API terms and project owners’ rights. The app does not redistribute project files. |
| Minecraft | No game files/assets are in this change | The app does not redistribute Minecraft. Any future runtime must use legitimate user/account access and respect Mojang/Microsoft terms. |

## Candidate runtime components (not integrated)

The list below is reported by the public Amethyst repository README/search
material; it is **not** a verified bill of materials for a pinned commit.
Versions, exact license text, build flags, notices and redistribution rights
must be checked from the source tree and binaries selected before integration.

| Candidate | Reported license in upstream README material | Decision |
| --- | --- | --- |
| Amethyst-Android | GNU LGPL v3 | Candidate runtime only; inspect exact repository/revision and comply with LGPL source/relinking notices before use. |
| PojavLauncher | LGPL-3.0; upstream repo is archived | Amethyst is described as successor. Do not copy code without preserving notices and checking any changed fork terms. |
| GL4ES | MIT | Not integrated; include copyright/license notice if selected. |
| MobileGlues | LGPL-2.1 | Not integrated; verify version and redistribution requirements. |
| ANGLE | “All Rights Reserved” reported | Do not include unless rights and redistribution terms are established. |
| OpenJDK mobile builds | GPLv2 reported | Verify the exact distribution, Classpath Exception/other notices, source offer and native binary obligations for the selected build. |
| LWJGL 3 | BSD-3-Clause reported | Not integrated; include required notices if selected. |
| LWJGLX compatibility layer | License reported as unknown | Do not include until its exact source and license are identified. |
| Mesa | MIT reported | Not integrated; verify components and notices if selected. |
| OpenAL / OpenAL Soft | GPLv2 reported for a listed upstream component | Verify the exact implementation and license; do not assume every OpenAL build has identical terms. |
| Krypton Wrapper, bhook, libepoxy, virglrenderer | MIT reported for listed components | Not integrated; verify exact versions and notices. |

## Sources and audit gaps

- [OneClient root manifest](./Cargo.toml) and [repository license](./LICENSE).
- [Amethyst-Android repository](https://github.com/AngelAuraMC/Amethyst-Android)
  and [published upstream README](https://github.com/Lapis-ORG/Amethyst-Android/blob/v3_openjdk/README.md)
  surfaced in repository search. The fork’s source and exact license files were
  not independently inspected for this change.
- [PojavLauncher repository](https://github.com/PojavLauncherTeam/PojavLauncher)
  reports an LGPL-3.0 license and archive status.
- [JUnit 4.13.2 artifact](https://repo1.maven.org/maven2/junit/junit/4.13.2/).

Before an APK release, generate a complete license report for all Gradle,
native, runtime and recursive submodule dependencies; bundle required notices
and source offers; have the relevant distribution terms reviewed; and confirm
that no Minecraft game assets are bundled.
