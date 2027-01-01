# OverlayViewManager

A library for overlay views on Android, published through JitPack. Apps that other people wrote use it, and so do [Overlay Battery Bar](https://github.com/75py/Android-OverlayBatteryBar) and [Temporary Brightness](https://github.com/75py/Android-TemporaryBrightness). README.md describes how to use it. This file holds what is easy to get wrong.

## Rules

- **The public API of `core` is a promise.** Within 3.x, keep source compatibility for Kotlin and Java callers. New fields of `OverlaySpec` go at the end with a default, and into its Java builder. Java callers use the builder, so binary compatibility of the constructor and `copy` is not promised between minor versions.
- **A change to the public API includes** its KDoc, README.md, CHANGELOG.md and tests from both Kotlin and Java.
- **Operations run on the main thread, finish before they return, and report failures in `OverlayResult`.** Do not queue work, swallow an exception of `WindowManager`, retry on your own or open permission screens. `docs/design/3.0.0-api.md` has the reasons.
- **Replace Java with Kotlin only where it helps the work at hand.** Keep a conversion apart from a change of behavior.
- **Code comments, KDoc, documents and comments in build files are in English.**
- **GitHub Actions are pinned to a commit hash**, with the version in a comment. Keep that for new ones.
- **This repository is public.** Call the maintainer 75py. Leave out other personal names, email addresses, and the names and contents of private repositories, also in commits and pull requests.

## Good to know

- `core/` is the library, `lint/` its custom lint checks, and `sample/` the demo app. The sample shows its own code from `sample/src/main/assets/`, so change both together.
- Resources of `core` start with `overlayviewmanager_`, so that they do not clash with those of an app.
- Overlays over other apps behave differently in each version of Android, in right-to-left languages and around display cutouts. Robolectric does not show that. Check such a change on an emulator.
- `V3_0_0_PLAN.md` and `docs/coordination/` are the records of the finished work on 3.0.0. Read them for the reasons. Their roles, models, review steps and branch rules no longer apply.

## Check your work

JDK 17 and Android SDK 36.

```sh
./gradlew :core:testDebugUnitTest :lint:test :sample:testDebugUnitTest
./gradlew :core:lintDebug :sample:lintDebug
./gradlew :core:assembleRelease :sample:assembleDebug
# With an emulator. CI does not run these:
./gradlew :core:connectedDebugAndroidTest :sample:connectedDebugAndroidTest
```

Run what fits the change. A change to documents alone needs no Gradle run. A change to windows, dragging, permission or lifecycle needs a regression test, and a run on an emulator. If you could not run those, say so in the pull request. When a test fails, fix the cause. Do not skip, loosen or delete the test to get green.

## Commits and pull requests

- Do the work yourself. Start subagents only when 75py asks for them.
- Commit subjects are short English imperatives. Titles and bodies of pull requests are in English. Replies to 75py are in Japanese.
- In the body, say what changes for apps that use the library, what you checked and how, and what nobody has checked yet. For a visible change, add pictures or a recording.
- Finish the work up to a pull request that is ready to read, without asking about steps that can be undone. Merging and creating the tag of a release are up to 75py. JitPack serves a tag as soon as someone asks for it, so a tag is a release.

## Code Review Rules

- **Broken callers.** Flag a change to the public API that stops Kotlin or Java code written for an earlier 3.x from compiling, or that changes what it does without an entry in CHANGELOG.md. Code in `internal` packages may change freely.
- **Windows that leak or lie.** Flag a path where a window stays after `dispose()` or after its Activity is gone, or where `state` or `OverlayResult` says something else than what `WindowManager` did, also when a callback calls back into the library.
