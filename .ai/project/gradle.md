# Gradle Configuration

## Version Management

- **Kotlin:** 2.4.10 · **AGP:** 9.3.1 · **KSP:** 2.3.9 · **Compose BOM:** 2026.06.01
  (all from [gradle/libs.versions.toml](../../gradle/libs.versions.toml); see
  [dependencies.md](dependencies.md) for the full table)

## Multi-Module Structure

- **Convention plugins:** `gradle/build-logic` (composite build via
  `includeBuild("gradle/build-logic")` in [settings.gradle.kts](../../settings.gradle.kts)),
  plugins under
  `gradle/build-logic/convention/src/main/kotlin/ir/vidzy/gradle/plugins/`:
  `ApplicationPlugin`, `ApplicationComposePlugin`, `TvPlugin`, `LibraryAndroidPlugin`,
  `LibraryAndroidComposePlugin`, `LibraryJvmPlugin`, `HiltPlugin`.
- **Version catalog:** `gradle/libs.versions.toml`, used throughout.
- **Modules:** see [module-layout.md](module-layout.md).

## Build Settings ([gradle.properties](../../gradle.properties))

- `org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8`
- `org.gradle.parallel` — commented out (**disabled**)
- `android.useAndroidX=true`, `android.enableJetifier=true`
- No `org.gradle.caching` entry found (build cache not explicitly enabled)

## Root Build Extras ([build.gradle.kts](../../build.gradle.kts))

- `installGitHooks` task copies `scripts/pre-commit` into `.git/hooks`, wired as a
  dependency of `build`/`assemble*`/`preBuild` on every subproject.
- `updateAiCore` task (added by this ai-core integration) runs
  `.ai/core/sync/update-core.sh` — see root `.gitmodules`.
- JVM target pinned to 17 for all Kotlin compile tasks.

## Enforcement

- **Ktlint / Detekt:** not found in the version catalog or convention plugins — TODO:
  confirm whether lint/style enforcement lives elsewhere (IDE inspection profile, CI
  script) or isn't set up yet.
- **Testing:** JUnit 4, Espresso, Robolectric present in the catalog; **MockK and Turbine
  are not** — see [dependencies.md](dependencies.md) for why that matters against
  `rules:testing-unit`.

---
**Last Updated:** 2026-09-16
