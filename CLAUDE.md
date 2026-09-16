# CLAUDE.md

Guidance for Claude Code. **Read `rules/conduct.md` first** (caveman style + behavior principles — applies to every response), **then `AGENTS.md`** for the shared bridge: directory layout, priority order, hard-rule summary, and context-loading discipline. This file adds only Claude-specific notes and the contribution guide for the shared core.

> **Path note:** In each Android project the shared core lives at `.ai/core/`; in the ai-core platform repo itself the same directories sit at the repo root.

## Repo Layout

This repo IS the shared core (no `.ai/core/` prefix here — see path note above). Top level: `agents/` (role defs), `bridges/` (per-agent bridge docs: `codex.md`, `antigravity.md`, `android-studio-ai.md`), `examples/`, `knowledge/`, `rules/`, `scripts/` (standalone CLIs backing skills, e.g. `gitlab-mr.sh`), `skills/` (one `SKILL.md` per skill), `sync/` (`relink-skills.sh`, `update-core.sh`, `contribute-core.sh` — run in *consuming* Android projects, not here), `templates/`, `workflows/`. `manifest.json` is the enablement source of truth; `README.md` is the full design doc.

No compiler, no test runner, no lint config — this is Markdown/JSON only. "Correctness" means: `manifest.json` parses (`jq . manifest.json`), and new/changed skills or rules pass the "Before Pushing" checklist below.

## Claude Code Specifics

- Skills are discovered via symlinks at `.claude/skills/<name>/SKILL.md`.
- Before scaffolding a feature, read `.ai/project/architecture.md` and `.ai/project/modules.md`.
- When reviewing code, check each dimension against the relevant rule and cite it by name (e.g., `rules:architecture`).

## How the Shared Core Syncs

Each Android project vendors the core as a **git submodule** at `.ai/core/` (added by `setup-ai-core.sh`, tracking branch `main`). To pull the latest:

```bash
./.ai/core/sync/update-core.sh   # or: ./gradlew updateAiCore — updates the submodule + relinks skills
git add .ai/core && git commit -m "chore: sync shared core from platform"
```

To contribute edits made inside `.ai/core` from a consuming project (commits, pushes a branch, opens an MR against `develop` via `scripts/gitlab-mr.sh`):

```bash
./.ai/core/sync/contribute-core.sh feat/FAMS_123-skills-my-change "feat(skills): my change"
```

**Never commit project-local context to the ai-core repo.** Project-specific content lives in `.ai/project/` in each project.

## Contributing to the Shared Core (ai-core repo)

Branch from `develop` as `type/FAMS_ID-scope-description` (scope: `skills`, `rules`, `workflows`, `knowledge`, `examples`); commit per `rules:git-branches-commits` (Conventional Commits); PR title in the same format; merge to `develop`, not `main`.

### Add or Update a Skill

Full spec: `rules:skill-authoring`. Short version:

1. Create `skills/<name>/SKILL.md` — frontmatter (`name` matching the directory, front-loaded `description`) + body with Purpose, Inputs, Required Context, Execution Steps, Acceptance Criteria, Failure Modes. No sidecar manifest — discovery is the `SKILL.md` itself.
2. Add ≥2 realistic examples in `examples/` (happy path, edge case, failure mode).
3. Symlink into every agent's discovery path:
   ```bash
   for target in .claude/skills .agents/skills .agent/skills .opencode/skills; do
     mkdir -p "$target"
     ln -sfn "$(git rev-parse --show-toplevel)/skills/<name>" "$target/<name>"
   done
   ```
4. Add the name to `enabledSkills` in `manifest.json`.

### Add or Update a Rule

1. Decide Hard Rule (architecture, DI, security, naming, git) vs Soft Constraint (may vary per project via `.ai/project/exceptions.md`).
2. Constraint in the first 1–2 sentences; examples + anti-patterns; under ~150 lines (split if longer); reference related rules by name, don't duplicate.
3. Set `"<name>": true` in the `activeRules` object in `manifest.json` (it's an object of booleans, not an array).

### Add or Update Knowledge

Descriptive, not prescriptive: explain the what/why, reference Rules by name (e.g., "See `rules:architecture`"), concrete examples, under ~150 lines. Set `"<camelCaseName>": true` in the `knowledge` object in `manifest.json`.

### Before Pushing — Checklist

- [ ] Skills: valid frontmatter, all Required Context files exist, ≥2 examples, in `enabledSkills`, symlinked into all four discovery paths
- [ ] Rules/Knowledge: enabled in the matching `manifest.json` object (`activeRules` / `knowledge`), no duplication with existing files
- [ ] JSON valid, no secrets, branch + commit follow `rules:git-branches-commits`

## See Also

- `AGENTS.md` — shared bridge (layout, priority order, hard rules, context loading)
- `README.md` — full architecture and design principles
- `manifest.json` — enabled skills, workflows, rules, knowledge
