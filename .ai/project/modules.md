# Module Descriptions

## `core:domain`
**Purpose:** Shared, pure-Kotlin business contracts used by both `domain` (app/tv) and `core:data`.

**Package:** `ir.vidzy.core.domain` · **Plugin:** `ir.vidzy.gradle.jvm.library` (no Android dependency)

**Dependencies:** none (project-local); Kotlin stdlib / coroutines only.

---

## `core:data`
**Purpose:** Shared data-layer foundation — base Retrofit/Gson wiring consumed by `data`.

**Package:** `ir.vidzy.core.data` (`data/` subpackage) · **Plugin:** `ir.vidzy.gradle.jvm.library`

**Dependencies:** `core:domain` (api), `retrofit` (api), `gson`.

---

## `core:ui`
**Purpose:** Shared Compose design system consumed by `app`, `tv`, and `downloader`.

**Package:** `ir.kidzyland.core.ui` (note: different root package than the rest of the
repo, which uses `ir.vidzy.*` — TODO: confirm intentional, e.g. tied to a rebrand, and
record in [decisions.md](decisions.md) if so) · **Plugin:** `ir.vidzy.gradle.android.library.compose`

**Dependencies:** Hilt, `lifecycle-runtime`, Compose (no project-local module deps).

---

## `domain`
**Purpose:** App/TV-facing use cases, repository interfaces, and domain models.

**Package:** `ir.vidzy.domain` · **Plugin:** `ir.vidzy.gradle.jvm.library` (pure JVM)

**Contains (top-level packages):** `usecase/`, `repository/`, `model/`, `util/`, `runtime/`, `base/`

**Dependencies:** `core:domain` (api), coroutines, Hilt core (annotations only, no
`hilt-android`), Paging common.

---

## `data`
**Purpose:** App/TV-facing repository implementations, remote/local data sources.

**Package:** `ir.vidzy.data` · **Plugin:** `ir.vidzy.gradle.android.library`

**Contains (top-level packages):** `api/`, `datasource/`, `repository/`, `mapper/`, `db/`,
`preferences/`, `di/`, `environment/`, `extension/`, `util/`, `runtime/`, `model/`

**Dependencies:** `domain`, `core:data`, Hilt (`hilt-android` + ksp).

**Consumed as:** `runtimeOnly(project(":data"))` from both `app` and `tv` — callers depend
on `domain`'s interfaces, `data` is only present so Hilt can bind the implementations at
runtime. This is the Clean Architecture dependency-inversion pattern working as intended.

---

## `downloader`
**Purpose:** Offline video download + playback-adjacent feature module.

**Package:** `ir.vidzy.downloader` · **Plugin:** `ir.vidzy.gradle.android.library`

**Contains (top-level packages):** `domain/`, `di/`, `notification/`, `playback/`, `util/`

**Dependencies:** `domain`, `core:ui`, Hilt (`hilt-android` + ksp). See
[architecture.md](architecture.md) for the note on this module reaching into `core:ui`.

---

## `app`
**Purpose:** Mobile application entry point.

**Package:** `ir.vidzy.app` · **Plugin:** `ir.vidzy.gradle.android.application`

**Navigation:** legacy Activity-per-screen (XML layouts under `feature/*`), Compose being
adopted incrementally (91 files use `setContent`/`@Composable`) — see
[navigation.md](navigation.md).

**Dependencies:** `domain`, `data` (runtimeOnly), `downloader`, `core:ui`, Google Services,
Compose compiler.

---

## `tv`
**Purpose:** Android TV application entry point.

**Package:** `ir.vidzy.tv` · **Plugin:** `ir.vidzy.gradle.android.tv`

**Navigation:** Jetpack Compose Navigation, nested per-feature graphs
(`MainNavHost.kt`, `LoginNavGraph.kt`, `SubscriptionNavGraph.kt`) — see
[navigation.md](navigation.md).

**Dependencies:** `core:ui`, `domain`, `data` (runtimeOnly), `downloader`, Hilt, Google Services.

---

## External (not Gradle modules)

`blurDialog/`, `vidzyDotsIndicator/`, `vidzyProgress/`, `logger/` sit at repo root but are
**not** in `settings.gradle.kts`. TODO: document what publishes/consumes them (the `jitpack`
maven repo in the root `build.gradle.kts` suggests they're published separately) — left as
an open item rather than guessed.

---
**Last Updated:** 2026-09-16
