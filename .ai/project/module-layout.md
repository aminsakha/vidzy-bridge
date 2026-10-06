# Module Layout

```
Vidzy (rootProject)
│
├── app ───────────────┐            (mobile application)
├── tv ────────────────┤            (Android TV application)
│                      │
│   both depend on:    ▼
│               domain ──► core:domain
│               data (runtimeOnly) ──► domain, core:data ──► core:domain
│               downloader ──► domain, core:ui
│               core:ui
│
gradle/build-logic (includeBuild, convention plugins)
```

Layer reading (top → bottom = presentation → business → data foundation):

| Layer | Modules |
|---|---|
| Presentation (entry points) | `app`, `tv` |
| Feature/util | `downloader` |
| Business (app/tv-facing) | `domain` |
| Data (app/tv-facing) | `data` |
| Shared UI | `core:ui` |
| Shared business contracts | `core:domain` |
| Shared data foundation | `core:data` |

External, not part of the Gradle build (`settings.gradle.kts` doesn't include them):
`blurDialog/`, `vidzyDotsIndicator/`, `vidzyProgress/`, `logger/` — consumed, if at all,
via the `jitpack` maven repo declared in [build.gradle.kts](../../build.gradle.kts). TODO:
confirm consumption path; not yet traced to a `libs.versions.toml` entry in this pass.

---
**Last Updated:** 2026-09-16
