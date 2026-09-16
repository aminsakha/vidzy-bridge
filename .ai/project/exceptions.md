# Project Exceptions

Deviations from Shared Core Rules (documented with rationale and review date).

## Current Exceptions

None (fully compliant with Shared Core).

---

## How to Add an Exception

1. Document the deviation (what rule, why, when to revisit)
2. Reference the rule being deviated from (`@rules/...`)
3. Include a review date (quarterly recommended)
4. Get team approval in PR

Example:
```
### Custom Scope: @ProductScoped
**Rule:** `@rules/architecture.md` — DI scoping
**Deviation:** Using custom @ProductScoped for product-specific singletons
**Rationale:** Needed to share state across feature:product-* modules
**Review Date:** 2026-10-07
```

---

**Maintained by:** [Your Name]
**Last Updated:** $(date +%Y-%m-%d)
