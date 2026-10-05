# Architectural Decisions

Append-only log. Add a new dated section per decision; never edit or remove an existing one.

## 2026-09-16 — ai-core platform adopted

**Decision:** Vendor `ai-core` as a git submodule at `.ai/core` (branch `main`), per the
platform's standard `setup-ai-core.sh` bootstrap.

**Rationale:** Bring Vidzy onto the shared Skills/Rules/Knowledge platform used across the
other 3 Android projects (`zypod`, `zybank`, `parandeh`), per the ai-core README's
consensus analysis (`.ai/core/manifest.json` → `consensus.projectsAnalyzed`).

**Consequence:** `.ai/project/*` (this directory) now carries Vidzy-specific context;
`.ai/core/*` is synced read-only via `./gradlew updateAiCore` and never edited locally
(edits go back via `.ai/core/sync/contribute-core.sh`).
