<div align="center">

<img src=".github/media/RepoBanner.png" alt="Repository Banner" />

# OneClient  |  OneLauncher
The monorepo containing the code for OneLauncher, OneClient, and their core backend.

OneClient is a Minecraft client featuring fully 100% open-source components, offering many packaged and pre-configured mods in one click.

</div>

## Installing

You can install the latest release of OneClient from our website: [https://polyfrost.org/projects/oneclient](https://polyfrost.org/projects/oneclient)
as well as our [GitHub releases](https://github.com/Polyfrost/OneLauncher/releases/latest).

| Windows (x86_64 & ARM64) | macOS (Intel & Apple Silicon) | Linux (x86_64)                                          |
|--------------------------|-------------------------------|---------------------------------------------------------|
| Installer 🔄      | DMG 🔄                        | AppImage 🔄                                             |
|                  | App Bundle 🔄                 | DEB                                                     |
|                  |                               | RPM                                                     |
|                  |                               | *[RPM (COPR)](https://copr.fedorainfracloud.org/coprs/polyfrost/OneClient/) 🔄 |
|                  |                               | [AUR](https://aur.archlinux.org/packages/oneclient-bin)|
|                  |                               | Flatpak|

> 🔄 = Has support for autoupdating built-in

<details>

<summary><h3>Flatpak Installation</h3></summary>

On most big distros, you can just double-click the .flatpak file to install it. You can also:
1. First, navigate to the folder the .flatpak was downloaded in: (e.g. Downloads)
```
cd Downloads
```
2. You can then install the package: (change filename with the one you downloaded)
```
flatpak install ./OneClient_2.11.0_linux_x86_64.flatpak 
```
</details>
<details>

<summary><h3>COPR Installation</h3></summary>

On supported distributions (RHEL, Fedora, etc.), you can make use of the Fedora COPR instead of using the AppImage or manually installing the RPM file.
1. First, you have to enable the repository:
```
sudo dnf copr enable polyfrost/OneClient
```
2. You can then install the package:
```
sudo dnf install oneclient-bin
```

</details>

## Contributing

We welcome contributions! Please read our [contributing guidelines](CONTRIBUTING.md) before getting started.


### Requirements

The project targets **Rust 1.97** or later. You can install Rust via [rustup](https://rustup.rs/).


### Building & Running

```sh
# Run the app
cargo run -p oneclient_app

# Build a release binary
cargo build -p oneclient_app --release
```


### Packaging / Releasing

Installers are produced with [**cargo-packager**](https://github.com/crabnebula-dev/cargo-packager)
(the standalone bundler spun out of the Tauri bundler). Config lives in
[`packages/oneclient_app/Cargo.toml`](./packages/oneclient_app/Cargo.toml) under
`[package.metadata.packager]`.

```sh
cargo install cargo-packager --locked

# Build the binary, then bundle it for the current OS:
cargo build --release -p oneclient_app
cargo packager --release -p oneclient_app --formats <targets>
#   Windows: nsis      macOS: app,dmg      Linux: deb,appimage
```


### Versioning

The workspace shares a single version, defined in the root [`Cargo.toml`](./Cargo.toml) under `[workspace.package]`.

Versions and release notes come from [Knope](https://knope.tech) change files in [`.changeset/`](./.changeset).
Add one per user-facing change with `knope document-change` (installed via `cargo install knope`). The
`OneClient Release Build` workflow consumes them, bumps the version, writes [`CHANGELOG.md`](./CHANGELOG.md),
and uses the new entry as the GitHub release body, which is what the launcher's changelog page shows.


## Code signing

This program uses free code signing provided by [SignPath.io](https://signpath.io?utm_source=foundation&utm_medium=github&utm_campaign=0install), and a certificate by the [SignPath Foundation](https://signpath.org?utm_source=foundation&utm_medium=github&utm_campaign=0install). We thank them very much to their contributions to OSS software!

## Android

The original OneClient application is a Rust desktop Minecraft launcher. The
separate [`android-app/`](./android-app/) project is a native Java Android
companion prototype; it is not a port of the desktop launcher and does not
install or run Minecraft Java Edition. Its current features are a touch-first
feature inventory, local appearance/tap-target preferences, read-only searches
against the public Modrinth API, and links to official project pages. It does
not install projects. Desktop accounts, instances, game launch, and other
integrations remain unavailable on Android.

See [`ANDROID_ARCHITECTURE.md`](./ANDROID_ARCHITECTURE.md),
[`ANDROID_FEATURE_MATRIX.md`](./ANDROID_FEATURE_MATRIX.md),
[`ANDROID_MIGRATION_PLAN.md`](./ANDROID_MIGRATION_PLAN.md),
[`ANDROID_PROGRESS.md`](./ANDROID_PROGRESS.md),
[`ANDROID_TEST_REPORT.md`](./ANDROID_TEST_REPORT.md),
[`SELF_CRITIQUE.md`](./SELF_CRITIQUE.md), and
[`THIRD_PARTY_LICENSES.md`](./THIRD_PARTY_LICENSES.md) for architecture,
feature status, plan, test evidence, review findings, and license caveats.
[`ANDROID_MIGRATION.md`](./ANDROID_MIGRATION.md) provides the initial
repository analysis and disposition.

### Build the Android companion

Install Android Studio or the Android SDK (platform 35 and build tools), JDK 17
or newer, and Gradle 8.9. Then build and test from the repository root:

```sh
gradle -p android-app assembleDebug
gradle -p android-app testDebugUnitTest
```

The debug APK is written to
`android-app/app/build/outputs/apk/debug/app-debug.apk`. The app supports
Android 6.0 (API 23) and later. Emulator/device verification is still required
for release readiness; see the migration document for the checks available in
the current environment.
