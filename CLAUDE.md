# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Vidzy is a kids' video streaming Android app (mobile + Android TV). It consumes the shared **ai-core** platform as a git submodule at `.ai/core/`.

**Read `.ai/core/rules/conduct.md` first, then `AGENTS.md`** (priority order, hard rules, context-loading discipline). Project-specific context lives in `.ai/project/` — read `architecture.md` and `modules.md` before scaffolding; check `exceptions.md` before flagging a rule violation; `known-issues.md` holds the last compliance audit. When reviewing, cite rules by name (e.g. `rules:architecture`).

## Commands

```bash
./gradlew :app:assembleDirectDebug        # mobile debug (flavors: direct, bazaar, myket, playstore)
./gradlew :tv:assembleTvDebug             # TV debug (single flavor: tv)
./gradlew :app:bundleBazaarRelease        # release AAB; assemble<Flavor>Release for APK
./gradlew :app:testDirectDebugUnitTest    # unit tests for one variant
./gradlew :app:testDirectDebugUnitTest --tests "ir.vidzy.app.util.deeplink.DeepLinkParserTest"
./gradlew :data:testDebugUnitTest         # library modules have no flavors
./gradlew updateAiCore                    # pull latest ai-core submodule + relink skills
```

- Unit tests: JUnit 4 + Robolectric + coroutines-test (no MockK/Turbine in the catalog yet). Tests live only in `app`, `data`, `downloader`.
- No Ktlint/Detekt. Formatting is **ktfmt `--kotlinlang-style`** (`scripts/ktfmt.jar`), applied to staged `.kt/.kts` files by the pre-commit hook.
- Android lint does not fail builds (`abortOnError = false`).

## Pre-commit Hook (side effects)

`scripts/pre-commit` is auto-installed into `.git/hooks` by any `build`/`assemble*`/`preBuild` task. On **every commit** it:
1. Increments `VERSION_DEBUG` in `gradle/build-logic/convention/src/main/kotlin/ir/vidzy/gradle/AppVersion.kt` and `TvVersion.kt` and stages them.
2. Runs ktfmt on staged Kotlin files and re-stages them.

So `AppVersion.kt`/`TvVersion.kt` change on every commit and often conflict on merge/pull — resolve by keeping the higher `VERSION_DEBUG` and the intended `VERSION_PATCH`. `versionCode = MAJOR*10000 + MINOR*100 + PATCH` (debug counter is not part of it).

## Architecture

```
app, tv    → domain, core:ui, downloader, data (runtimeOnly)
data       → domain, core:data
domain     → core:domain (api)        # pure JVM
core:data  → core:domain              # pure JVM, Retrofit/Gson base
core:ui    → (none)                   # shared Compose design system, package ir.kidzyland.core.ui
downloader → domain, core:ui          # offline download + playback
```

- `app` and `tv` are two independent entry points (`VidzyApp`, `App`, both `@HiltAndroidApp`) sharing the same domain/data stack. `data` is `runtimeOnly` — presentation code must depend on `domain` interfaces only; Hilt binds implementations from `data/.../di/`.
- **Navigation diverges:** `tv` uses Compose Navigation with nested per-feature graphs (`tv/.../common/navigation/MainNavHost.kt`); `app` is legacy Activity-per-screen under `app/.../feature/*`, migrating screen-by-screen to Compose via `setContent`.
- Networking: Retrofit + **Gson** (`data/.../di/NetworkModule.kt`), token refresh via OkHttp `Authenticator` (`TokenRefresher`). Results use a custom `Result`/`Error` hierarchy in `domain/.../base/` — follow it rather than introducing `DomainException`.
- Build config is centralized in convention plugins under `gradle/build-logic/convention/src/main/kotlin/ir/vidzy/gradle/plugins/` (`ApplicationPlugin`, `TvPlugin`, library/Hilt plugins). Flavors, signing, `buildConfigField`s and SDK versions are defined there, not in module `build.gradle.kts`. Secrets (`ADTRACE_KEY`, `BAZAAR_RSA_KEY`, `MYKET_RSA_KEY`, payment URLs) come from Gradle properties; signing uses `vidzy.keystore` + `KEYSTORE_PASSWORD`/`KEY_NAME`/`KEY_PASSWORD` env vars.
- Flavor-specific billing: `bazaarImplementation` (Poolakey), `myketImplementation` (Myket billing) — flavor source sets under `app/src/<flavor>/`.
- `blurDialog/`, `vidzyDotsIndicator/`, `vidzyProgress/`, `logger/` are **not** Gradle modules (consumed via jitpack); don't edit them expecting the build to pick changes up.
- Crash reporting: Firebase Crashlytics + backend ClientMessage (`app_crash`). The custom uncaught-exception handler is installed in `Application.attachBaseContext` (`VidzyApp`, tv `App`) so Crashlytics wraps it and delegates to it; it opens `CrashActivity`, which sends the ClientMessage report. Never call `Thread.setDefaultUncaughtExceptionHandler` elsewhere — it would cut Crashlytics out.
- Deep links: marketing links `https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/<path>`, internal `vidzy://web.vidzy.ir/<path>` (paths: `home`, `films/{id}`, `seasons/{id}`, `episodes/{id}`, `users/subscription/{id}`, `tag-data/{tag}`, `challenges/{id}`). Parsing in `app/.../util/deeplink/`. Analytics events documented in `docs/Events.md`.

## Git & CI

- Default branch for MRs: `develop` (GitLab). Branch/commit format per `rules:git-branches-commits` (Conventional Commits).
- CI (`.gitlab-ci.yml` → `.gitlab/*.yaml`): push to `develop` builds debug APKs (direct, tv, bazaar, myket); tags `rc-*` / `rc-tv-*` build RCs; tags `vX.Y.Z` / `tv-*` build production.
- `.ai/core` is a submodule — don't commit project-specific content into it; contribute upstream with `./.ai/core/sync/contribute-core.sh <branch> "<message>"`.
