# Dependencies

Version source: [gradle/libs.versions.toml](../../gradle/libs.versions.toml) (version
catalog, 248 lines) — no BOM override beyond the Compose BOM below.

## Key Versions (as of this pass)

| Library | Version |
|---|---|
| Kotlin | 2.4.10 |
| AGP | 9.3.1 |
| KSP | 2.3.9 |
| Compose BOM | 2026.06.01 |
| Hilt | 2.60.1 |
| Hilt AndroidX (`hilt-navigation-compose` etc.) | 1.4.0 |
| Coroutines | 1.11.0 |
| Retrofit | 3.0.0 |
| OkHttp logging | 5.4.0 |
| Room | 2.8.4 |
| Coil | 3.5.0 |
| Paging | 3.5.0 |
| Lifecycle | 2.11.0 |

## Repositories

Declared in both [settings.gradle.kts](../../settings.gradle.kts) and
[build.gradle.kts](../../build.gradle.kts): `maven.myket.ir` (private), Google, Maven
Central, JitPack.

## Testing Dependency Gap

Version catalog has `junit` 4.13.2, `androidxJunit`, `espressoCore`, `robolectric` — but
**no MockK, no Turbine** entries found. Shared Core's `rules:testing-unit` mandates
JUnit 4 + MockK + Turbine as the hard-ruled unit test stack. This is a real gap, not
speculative — flagged in [known-issues.md](known-issues.md) rather than silently assumed
compliant.

No `ktlint`/`detekt` plugin found in the root or convention-plugin build files either.

---
**Last Updated:** 2026-09-16
