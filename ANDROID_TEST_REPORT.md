# Android test report

## Environment and test boundary

This workspace has Java 27. It does not have a `gradle` executable or `adb`
executable. No Android emulator or physical Android device was available to
test. Attempts to obtain a separate Android/Gradle toolchain were not approved.
No APK was built, installed, or launched.

## Checks actually run

| Check | Result | Evidence |
| --- | --- | --- |
| `git diff --check` | Passed | No whitespace/error output. |
| Parse Android manifest/layout/value XML | Passed | Python `xml.etree.ElementTree` parsed 4 files. |
| Compile `ModrinthProject.java` with installed JDK | Passed | `javac -d <session validation directory> android-app/app/src/main/java/org/polyfrost/oneclient/mobile/ModrinthProject.java`; generated class removed afterward. |
| Search Android module for placeholder markers | Passed | `rg` search for `TODO`, `FIXME`, `placeholder`, `NOT_IMPLEMENTED` found no matches. This does not imply feature completeness. |
| Live Modrinth search response | Blocked | Request to `https://api.modrinth.com/v2/search?limit=1&query=fabric` failed with `curl: (6) Could not resolve host: api.modrinth.com`; no response schema was verified. |

## Checks attempted but blocked

| Command | Result |
| --- | --- |
| `gradle -p android-app testDebugUnitTest` | Exit 127: `gradle: command not found`. Gradle configuration, app Java compilation, unit tests and APK generation are therefore unverified. |
| `adb devices -l` | Exit 127: `adb: command not found`. No install, navigation, lifecycle, touch, network or gameplay tests could run. |

The JUnit tests under `android-app/app/src/test/` are **written but not run**.
The standalone JDK compilation does not compile `MainActivity` or Android
resources.

## Required follow-up test matrix

1. Run `gradle -p android-app testDebugUnitTest` and
   `gradle -p android-app assembleDebug` with JDK 17+, Android platform 35 and
   the configured Android Gradle plugin.
2. Install the debug APK on an API 23+ emulator and a real ARM64 Android device.
3. Test tab navigation, Back, text entry/IME search, rapid repeated requests,
   offline/HTTP error/empty results, malformed result fields, light/dark
   preference persistence, tap-target sizing, rotation, background/resume and
   external links.
4. Only after a runtime is integrated, separately test actual game launch,
   world rendering, audio, multi-touch actions, multiplayer, supported mods,
   crashes, memory, frame pacing, thermal behavior and battery usage.

Do not infer any of these results from XML parsing or helper compilation.
