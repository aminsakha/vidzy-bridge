# Agent Bridge — ai-core

Entry point for any AI agent (Claude Code, Codex, Antigravity, OpenCode, Android Studio AI) working in a repository that uses the shared **ai-core** platform. This file is a pointer, not an adapter — no prompt formats, no tool-specific logic.

> **Path note:** In each Android project the shared core lives at `.ai/core/`. In the ai-core platform repo itself, the same directories sit at the repo root (drop the `.ai/core/` prefix).

## Conduct

**Read `rules/conduct.md` first — applies to every response.** Caveman style (terse, technical substance exact) + behavior principles (accuracy over agreement, ask on ambiguity, state assumptions, surface trade-offs).

## Where Things Are

```
.ai/core/            # Shared core (synced from the ai-core platform repo)
├── manifest.json    # Entry point: enabled skills, workflows, rules, knowledge
├── agents/          # Agent role definitions
├── skills/          # Executable capabilities (one SKILL.md per skill)
├── workflows/       # Task orchestration sequences
├── rules/           # Mandatory constraints
├── knowledge/       # Descriptive patterns and context
├── examples/        # Reference implementations
├── templates/       # Code scaffolding
└── README.md        # Full architecture and design principles
.ai/project/         # Project-specific context (architecture.md, modules.md, exceptions.md, …)
```

## Priority Order

1. **Hard Rules** in `.ai/core/rules/` always win — never overridden.
2. **Documented exceptions** in `.ai/project/exceptions.md` override soft constraints only (e.g., navigation framework, UseCase scoping).
3. Everything else in `.ai/project/` is descriptive context, not a constraint.

If code violates a rule, check `.ai/project/exceptions.md` first: documented exception → compliant, don't flag; otherwise flag it and cite the rule by name.

## Hard Rules

Every file in `rules/` is mandatory and leads with its constraint — the files are authoritative, load the one you're enforcing:

`conduct` · `architecture` · `coding` · `compose-ui` · `naming` · `exception-handling` · `testing-unit` · `git-branches-commits` · `git-workflow` · `security-data` · `security-auth` · `skill-authoring`

## How to Load Context

1. Read `manifest.json` for what's enabled.
2. Prefer Workflows (`workflows/`) over ad-hoc prompting; a workflow lists the Skills it calls.
3. A Skill is exactly one `SKILL.md` (YAML frontmatter `name`/`description` + Markdown body). Load **only** the files its "Required Context" section lists — never the whole `rules/` or `knowledge/` tree.
4. Load a rule file when enforcing it; load knowledge files when you need to understand a pattern.

**Skill discovery paths** (all symlinks into `skills/<name>/`): `.claude/skills/` (Claude Code), `.agents/skills/` (Codex), `.agent/skills/` (Antigravity), `.opencode/skills/` (OpenCode). See `rules:skill-authoring` and the README's [Skills: Format and Multi-Agent Discovery](README.md#skills-format-and-multi-agent-discovery).

## Agent-Specific Setup

- **Claude Code** — `CLAUDE.md` at repo root
- **OpenCode** — reads this file natively, falls back to `CLAUDE.md`; no extra bridge
- **Codex** — `bridges/codex.md`
- **Antigravity** — `bridges/antigravity.md`
- **Android Studio AI** — `bridges/android-studio-ai.md`

## See Also

- `README.md` — full architecture, design principles, sync model
- `CLAUDE.md` — Claude Code bridge + shared-core contribution guide
- `manifest.json` — what's enabled
