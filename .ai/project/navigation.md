# Navigation

Two independent presentation entry points, two different navigation strategies.
See [architecture.md](architecture.md) for why this isn't treated as a defect.

## `tv` — Jetpack Compose Navigation

- `tv/src/main/java/ir/vidzy/tv/mainActivity/MainActivity.kt` — hosts the root `NavHost`.
- `tv/src/main/java/ir/vidzy/tv/common/navigation/MainNavHost.kt` — top-level graph.
- `tv/src/main/java/ir/vidzy/tv/common/navigation/LoginNavGraph.kt` — nested login flow.
- `tv/src/main/java/ir/vidzy/tv/common/navigation/SubscriptionNavGraph.kt` — nested
  subscription flow.
- `tv/src/main/java/ir/vidzy/tv/characterList/CharacterListScreen.kt` — a destination
  composable.

TODO: enumerate all destinations/routes and any deep links per `knowledge:navigation` —
not exhaustively traced in this pass; the files above are the graph entry points found.

## `app` — legacy Activity-per-screen

No `NavHost` in `app/src/main` (only a debug-only one in
`app/src/debug/java/ir/vidzy/app/view/activity/api_log/ApiLogActivity.kt`, unrelated to
production navigation). Screens are separate `Activity` classes under
`app/src/main/java/ir/vidzy/app/feature/*` (e.g. `LoginActivity`, `SerialActivity`,
`PlayVideoActivity`, `SplashActivity`, `VideoListActivity`, `FavouritesActivity`,
`SubscriptionActivity`, `SingleMoviesActivity`), navigating via Intents, with individual
screens migrated to Compose internally (`setContent`) rather than a shared nav graph.
The recent `refactor/subscriptions-compose-mvi-cleanup` merge (see git log) indicates this
migration is active, screen by screen.

**Recommendation for `exceptions.md`:** if `app`'s Activity-based navigation is expected to
persist rather than converge on Compose Navigation, it should be recorded there with a
review date, per Shared Core's conflict-resolution framework (soft constraint, not silently
diverging).

---
**Last Updated:** 2026-09-16
