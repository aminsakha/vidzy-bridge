# Project Architecture

## Module Structure

Modules declared in [settings.gradle.kts](../../settings.gradle.kts):

- `:app` — mobile application (`ir.vidzy.gradle.android.application`)
- `:tv` — Android TV application (`ir.vidzy.gradle.android.tv`)
- `:domain` — app/tv-facing use cases (`ir.vidzy.gradle.jvm.library`, pure JVM)
- `:data` — app/tv-facing repository implementations (`ir.vidzy.gradle.android.library`)
- `:core:domain` — shared business entities/contracts (`ir.vidzy.gradle.jvm.library`, pure JVM)
- `:core:data` — shared data layer, Retrofit/Gson base (`ir.vidzy.gradle.jvm.library`, pure JVM)
- `:core:ui` — shared Compose design system (`ir.vidzy.gradle.android.library.compose`)
- `:downloader` — offline video download feature/util module (`ir.vidzy.gradle.android.library`)

Convention plugins live in [gradle/build-logic/convention](../../gradle/build-logic/convention/src/main/kotlin/ir/vidzy/gradle/plugins) (`ApplicationPlugin`, `ApplicationComposePlugin`, `TvPlugin`, `LibraryAndroidPlugin`, `LibraryAndroidComposePlugin`, `LibraryJvmPlugin`, `HiltPlugin`).

**Not Gradle modules** (top-level dirs, not in `settings.gradle.kts`, resolved via the `jitpack` maven repo instead): `blurDialog/`, `vidzyDotsIndicator/`, `vidzyProgress/`, `logger/`. TODO: confirm these are externally-published libraries kept in-repo for reference/history, or dead source trees to remove.

## Dependency Graph (as built, from each module's `build.gradle.kts`)

```
app        → domain, data (runtimeOnly), downloader, core:ui
tv         → core:ui, domain, data (runtimeOnly), downloader
data       → domain, core:data
domain     → core:domain (api)
downloader → domain, core:ui
core:data  → core:domain (api)
core:ui    → (no project deps)
core:domain→ (no project deps)
```

- `app` and `tv` are two independent presentation entry points sharing the same
  `domain`/`data`/`core:*` stack — not a single UI module as the generic template assumed.
- `data` depends on `domain` directly (not just its interfaces module) — TODO: confirm
  whether `domain` here plays the "contracts" role Shared Core expects of `core:domain`,
  or whether this is intentional given `domain` sits above `core:domain`.
- `downloader` depends on `core:ui` — a feature/util module reaching into the shared UI
  layer. Not a `rules:architecture` violation in the strict Domain/Data/UI sense (`downloader`
  isn't one of those three canonical modules), but flagged in [known-issues.md](known-issues.md)
  as worth a second look since it also sits alongside `domain`, a pure-Kotlin module.

## DI Setup

Hilt (`@HiltAndroidApp` in both entry points: `app/.../VidzyApp.kt`, `tv/.../App.kt`).
`HiltPlugin` convention plugin wires `hilt-android` + `ksp` per module. Scoping matches
Shared Core hard rules (`rules:architecture`) — TODO: spot-check `@Singleton` on
repositories/data sources and `@HiltViewModel` on ViewModels project-wide (not yet verified
line-by-line for this doc pass).

## Navigation

Two different strategies per entry point — a documented divergence, not a defect:

- **`tv`**: Jetpack Compose Navigation, nested per-feature graphs
  (`tv/.../common/navigation/MainNavHost.kt`, `LoginNavGraph.kt`, `SubscriptionNavGraph.kt`).
  Matches the Shared Core best practice in `knowledge:navigation`.
- **`app`**: legacy Activity-per-screen (XML layouts + `Activity` classes under
  `app/.../feature/*`), with Compose (`setContent`/`@Composable`, 91 files) adopted
  incrementally per screen rather than a single Compose nav graph yet. See
  [navigation.md](navigation.md) and [exceptions.md](exceptions.md).

See `.ai/core/knowledge/navigation.md` for the Shared Core pattern being migrated toward.

---
**Last Updated:** 2026-09-16
