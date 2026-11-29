# ADR 0138: The Decisions table lives in decisions.md, merged with union

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 18. Extends [ADR 0128](0128-claude-code-rules-skills-and-checks.md).

## Context

- Every ADR adds a row at the end of the Decisions table in plan.md, so every two branches that each record a decision
  conflict on the same last line (PR #114 did).

## Decision

1. The table and its intro move, unchanged, to `msc-docs/docs/decisions.md`. plan.md keeps `## Decisions` and a one-line
   pointer.
2. `.gitattributes` marks `msc-docs/docs/decisions.md merge=union`: a merge keeps the new rows of both sides.
3. `DecisionsIndexTest` reads decisions.md (and still every ADR) and also fails on a repeated row or a row without
   three cells, which is what a bad union merge would leave. The `decisions` input of `repoChecks` names the same file.
4. CLAUDE.md, the `adr` skill and the adr rule say: add the row to decisions.md.

## Consequences

- Branches that each append a row merge without a conflict; checked with two throwaway branches.
- Union keeps both sides' lines even when two branches edit the same row: the duplicate-row check then fails, and a
  person picks one.
- plan.md is shorter by 150 lines.
