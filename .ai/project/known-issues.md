# Known Issues / Tech Debt

## Testing stack gap vs. Shared Core hard rule

`rules:testing-unit` mandates JUnit 4 + MockK + Turbine for unit tests. The version catalog
([gradle/libs.versions.toml](../../gradle/libs.versions.toml)) has JUnit 4, Espresso, and
Robolectric, but **no MockK or Turbine** entries. Either the stack is provided some other
way (not found in this pass) or unit tests here aren't yet on the mandated stack.

## `app` navigation not yet on Compose Navigation

`app` uses Activity-per-screen + XML layouts, with Compose adopted screen-by-screen
(`setContent`), rather than the Compose Navigation graph `tv` already uses. Migration is
in progress (see `refactor/subscriptions-compose-mvi-cleanup` in recent git log). Not
recorded in [exceptions.md](exceptions.md) yet — should be, with a review date, if the
migration doesn't have a firm target.

## `downloader` depends on `core:ui`

`downloader` (a feature/util module, alongside pure-Kotlin `domain`) pulls in the shared
Compose design system. Not a strict `rules:architecture` violation (neither module is one
of the three canonical Domain/Data/UI layers), but worth confirming it's intentional rather
than an accidental UI leak into what's otherwise a background/service-style module — see
[architecture.md](architecture.md).

## Lint/style enforcement not found

No Ktlint or Detekt entries in the version catalog or convention plugins. TODO: confirm
whether this is enforced elsewhere (Android Studio inspection profile, a CI-only script)
before treating it as a gap.

## Unresolved top-level directories

`blurDialog/`, `vidzyDotsIndicator/`, `vidzyProgress/`, `logger/` exist at repo root but
aren't Gradle modules (not in `settings.gradle.kts`) — see [modules.md](modules.md#external-not-gradle-modules).

## 2026-09-16 — audit-project-compliance findings

Full-repo sweep against `.ai/core/rules/*`. Critical/Major items, ranked:

**Critical:**
- `HttpLoggingInterceptor` set to `Level.BODY` with no `BuildConfig.DEBUG` gate on all
  three OkHttp clients in `data/src/main/java/ir/vidzy/data/di/NetworkModule.kt:92,109,163`
  — logs full headers/bodies (including the `accessToken` header added by
  `data/src/main/java/ir/vidzy/data/api/middleware/HeaderInterceptor.kt:52`) to Logcat in
  release builds. Violates `rules:security-data` §4.
- Auth tokens (`userToken`, `refreshToken`, `parentIdToken`, `parentRefreshToken`,
  `savedRefreshTokens`) stored in plain `SharedPreferences` with no encryption —
  `data/src/main/java/ir/vidzy/data/preferences/VidzyPreferences.kt:62-76,145-147`,
  `data/src/main/java/ir/vidzy/data/di/PreferencesModule.kt:22-26`. Violates
  `rules:security-data` §1/§2.
- Force-unwrap (`!!`) crash risk on legitimately-nullable state in
  `app/src/main/java/ir/vidzy/app/viewmodel/ChallengeViewModel.kt:208,229,308,385,398,487`.
  Violates `rules:coding` §1. 72 occurrences total across `app`/`tv` outside tests
  (e.g. `MainViewModel.kt:285,290`, `FirebaseMessagingService.kt:62,70,77,91`).

**Major:**
- All 12 repository implementations under `data/src/main/java/ir/vidzy/data/repository/`
  are bound via `@Binds` in `SingletonComponent` but not annotated `@Singleton` — Dagger
  creates a new instance per injection instead of the mandated singleton. Violates
  `rules:architecture` §4/§6.
- Non-conventional commit messages in recent history (e.g. `aec6ffff`, `9df990b2`,
  `3a900224`) — violates `rules:git-branches-commits` §2. Looks like a hygiene lapse, not
  systemic (later commits do follow the convention).

**Candidates for `exceptions.md`** (systemic, predate ai-core, need a team decision rather
than a unilateral fix — not added to `exceptions.md` here since that file requires PR
approval per its own template):
- Gson (`converter-gson`) used repo-wide instead of the mandated Moshi
  (`rules:architecture` §9) — ~19 files, wired in `NetworkModule.kt`.
- Custom `Result`/`Error` sealed hierarchy (`domain/src/main/java/ir/vidzy/domain/base/`)
  used throughout instead of the mandated `DomainException` hierarchy
  (`rules:exception-handling` §1).
- `core:ui`'s `ir.kidzyland.*` package root, diverging from `ir.vidzy.*` elsewhere
  (`rules:naming` §1) — already an open TODO in `modules.md`.
- `app`'s Activity-based navigation (see above) should also graduate here with a review
  date once/if the Compose migration has no firm target.

**Minor:** `HomeSectionDto` fields all nullable despite being treated as required by its
mapper (`rules:coding` §4); `HomeSectionMapper.kt` mapper placement/DI pattern isolated
lapse (`rules:naming` §9); `TokenRefresher.kt:15` `RETRY_LIMIT` not a `const val`
(`rules:naming` §3); shipped `FIXME` in `PreferencesModule.kt:16`; leftover
Android-Studio-template `ExampleUnitTest.kt` in `data` and `downloader` test sources.

**Knowledge drift (not a violation):** `TokenRefresher`'s blocking `.execute()` Retrofit
calls diverge from `knowledge:coroutines-flow`'s no-blocking-calls guidance, but it's
implementing OkHttp's synchronous `Authenticator` interface — likely a deliberate,
unavoidable exception rather than an oversight.
