# Glossary

Project-specific terminology (Vidzy). Shared Android/Clean Architecture terms live in
`.ai/core/knowledge/*`, not here.

| Term | Meaning |
|---|---|
| `app` | The mobile Android application entry point (as opposed to `tv`). |
| `tv` | The Android TV application entry point, separate app sharing `domain`/`data`/`core:*`. |
| `downloader` | The offline video download + playback feature module. |
| Myket | Iranian app store / maven mirror (`maven.myket.ir` repository); also `app/myket/` build variant dir. |
| Direct | A release/distribution flavor (`app/direct/`), distinct from the store (Myket) flavor. |

TODO: expand with domain-specific vocabulary (content/catalog terms, subscription tiers,
etc.) as they come up — left minimal rather than guessed in this pass.

---
**Last Updated:** 2026-09-16
