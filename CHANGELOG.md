# Change Log

## [3.0.0](https://github.com/75py/Android-OverlayViewManager/tree/3.0.0) (2026-12-30)
[Full Changelog](https://github.com/75py/Android-OverlayViewManager/compare/2.0.0...3.0.0)

- Introduce immutable `OverlaySpec` configuration, Java builders and Kotlin copy-based updates, and synchronous `OverlayResult` outcomes with classified failures.
- Define Activity/application ownership and explicit transactional disposal. Activity destruction releases owned references; application owners retain failed-disposal handles for retry.
- Replace overlay fluent configuration, visibility getters and library-owned permission dialogs with the new state/spec API and host-owned permission flow. See the [2.x migration guide](docs/migration/2.x-to-3.0.md).
- Remove the 2.x methods outright instead of deprecating them: the `OverlayView` setters, the `OverlayViewManager` permission and display-size helpers, `PermissionRequestDialogFragment` with its strings, and the public `DraggableOnTouchListener`. `core` no longer depends on AndroidX Fragment, and `OverlayView` handles can be created only through `OverlayViewManager`.
- Rework window geometry, drag handling and managed pass-through opacity admission. A drag normalizes the spec to top-left offsets without margins; with `allowOutsideBounds` it keeps the gravity and margins. `START` and `END` now resolve correctly on the first show in an RTL configuration.
- Remove the optional Timber integration: the `overlayviewmanager-opt-timber` artifact and `DebugOverlayTree` have no replacement. With one published artifact, the JitPack dependency becomes `com.github.75py:Android-OverlayViewManager`.
- Keep the screen-brightness override for both Activity and application overlays, now as `OverlaySpec.screenBrightness`.
- Raise minimum Android support to API 23 and modernize the build to JDK 17, SDK 36, Gradle 9.4.1 and AGP 9.2.1 with built-in Kotlin.
- Retarget the bundled lint check to `OverlaySpec.Builder.setAllowOutsideBounds` and rename its issue id from `ALLOW_VIEW_TO_EXTEND_OUTSIDE_SCREEN` to `ALLOW_OUTSIDE_BOUNDS`.
- Update CI and Java/Kotlin regression coverage, add device tests for drag geometry, cross-UID pass-through and permission flows, and add `jitpack.yml` for JDK 17 builds.

## [1.1.0](https://github.com/75py/Android-OverlayViewManager/tree/1.1.0) (2018-01-10)
[Full Changelog](https://github.com/75py/Android-OverlayViewManager/compare/1.0.0...1.1.0)

**Merged pull requests:**

- Fix WindowLeaked [\#16](https://github.com/75py/Android-OverlayViewManager/pull/16) ([75py](https://github.com/75py))
- Add “setScreenBrightness\(float\)” function [\#15](https://github.com/75py/Android-OverlayViewManager/pull/15) ([75py](https://github.com/75py))

## [1.0.0](https://github.com/75py/Android-OverlayViewManager/tree/1.0.0) (2018-01-04)
[Full Changelog](https://github.com/75py/Android-OverlayViewManager/compare/0.2.1...1.0.0)

**Merged pull requests:**

- Release 1.0.0 [\#14](https://github.com/75py/Android-OverlayViewManager/pull/14) ([75py](https://github.com/75py))
- Improve DebugOverlayTree code quality [\#13](https://github.com/75py/Android-OverlayViewManager/pull/13) ([75py](https://github.com/75py))
- Update dependencies [\#12](https://github.com/75py/Android-OverlayViewManager/pull/12) ([75py](https://github.com/75py))

## [0.2.1](https://github.com/75py/Android-OverlayViewManager/tree/0.2.1) (2017-12-02)
[Full Changelog](https://github.com/75py/Android-OverlayViewManager/compare/0.2.0...0.2.1)

**Merged pull requests:**

- Fix build settings [\#11](https://github.com/75py/Android-OverlayViewManager/pull/11) ([75py](https://github.com/75py))

## [0.2.0](https://github.com/75py/Android-OverlayViewManager/tree/0.2.0) (2017-11-26)
[Full Changelog](https://github.com/75py/Android-OverlayViewManager/compare/sample-0.2.0...0.2.0)

**Closed issues:**

- Publish the sample app on Google Play [\#8](https://github.com/75py/Android-OverlayViewManager/issues/8)

## [sample-0.2.0](https://github.com/75py/Android-OverlayViewManager/tree/sample-0.2.0) (2017-11-26)
[Full Changelog](https://github.com/75py/Android-OverlayViewManager/compare/0.1.0...sample-0.2.0)

**Closed issues:**

- Use GrantPermissionRule [\#3](https://github.com/75py/Android-OverlayViewManager/issues/3)

**Merged pull requests:**

- Publish on google play [\#9](https://github.com/75py/Android-OverlayViewManager/pull/9) ([75py](https://github.com/75py))
- Change the way to generate OverlayView instance [\#7](https://github.com/75py/Android-OverlayViewManager/pull/7) ([75py](https://github.com/75py))
- Change the interface of OverlayViewManager class [\#6](https://github.com/75py/Android-OverlayViewManager/pull/6) ([75py](https://github.com/75py))
- Add test code [\#5](https://github.com/75py/Android-OverlayViewManager/pull/5) ([75py](https://github.com/75py))
- Update build settings [\#4](https://github.com/75py/Android-OverlayViewManager/pull/4) ([75py](https://github.com/75py))
- Down "minSdkVersion" to 16 [\#2](https://github.com/75py/Android-OverlayViewManager/pull/2) ([75py](https://github.com/75py))

## [0.1.0](https://github.com/75py/Android-OverlayViewManager/tree/0.1.0) (2017-11-12)


\* *This Change Log was automatically generated by [github_changelog_generator](https://github.com/skywinder/Github-Changelog-Generator)*