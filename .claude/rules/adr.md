---
paths:
  - "msc-docs/docs/adr/**"
  - "msc-docs/docs/decisions.md"
---

# Decision records (ADR 0128)

- New ADR: use the `adr` skill. Its `next-adr-number.sh` fetches gitea and takes the next number not used on `main` or
  on any open branch; it writes the file and adds the decisions.md row. Two ADR files with one number fail
  `DecisionsIndexTest`.
- Shape: `# ADR NNNN: <decision as a short sentence>`, then one status paragraph, then `## Context`, `## Decision`,
  `## Consequences`. The status paragraph starts `Status: accepted, YYYY-MM-DD.` and says who decided ("Decided by
  Claude", "on the Operator's word") with his words quoted when they set the rule.
- Accepted ADRs bind current work; superseded parts don't. When a new ADR replaces all or part of an old one, the new
  status paragraph says `Supersedes [ADR NNNN](NNNN-x.md)` (or "supersedes the X step (ADR NNNN)") and the old one's
  status paragraph gets `Superseded by [ADR MMMM](...)` or `Partly superseded by [ADR MMMM](...): <what is gone>`.
  `DecisionsIndexTest` fails when the old one isn't marked.
- If a task conflicts with an accepted ADR, don't work around it: write a new ADR that supersedes it (the Operator wants
  decisions recorded, not asked).
- Keep the text current. Change an accepted ADR only for a substantive change and say so in its status ("Amended
  YYYY-MM-DD: ..."); git is the changelog. Results and measurements go in a short section at the end.
- Every ADR needs a row (or a mention) in the Decisions table (decisions.md): `| <topic> (YYYY-MM-DD) | <decision in one line> |
  [ADR NNNN](adr/NNNN-x.md) |`. Check with `./gradlew :msc-core:repoChecks --tests '*DecisionsIndexTest*'`.
- Write plainly: short sentences, concrete names (classes, tools, files), numbers where they exist. An agent reads the
  status paragraph and the Decision section first, so those must stand alone.
