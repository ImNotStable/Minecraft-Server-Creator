# ADR 0151: ADR numbers are taken across open Gitea branches, and a repo check fails on two ADRs with one number

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 28. Extends
[ADR 0128](0128-claude-code-rules-skills-and-checks.md) and [ADR 0138](0138-decisions-file.md).

## Context

ADR numbers clashed twice on 2026-11-29: 0143 (run diff, game brief) and 0145 (review record, `player_test until`).
Each time a builder took main's highest number plus one while an open branch already held it. Git merges the two files
cleanly (different names) and each branch's CI passes alone, so the clash showed only after both merged, and cost a
renumber of the file, its decisions.md row and every `ADR 014x` mention. `.claude/skills/adr/next-adr-number.sh`
already scanned every ref, but the skill fetched `origin` (GitHub, which carries only `main`), so Gitea's open
branches were never seen. Main also holds an older clash: two `0056-*` files.

## Decision

1. `next-adr-number.sh` fetches `gitea` itself (30 s timeout). Without a `gitea` remote or when it is unreachable
   (cloud sessions) it fetches `origin`, checks what it has and prints a warning on stderr. The `adr` skill and
   `.claude/rules/adr.md` say so.
2. `DecisionsIndexTest.noTwoAdrsShareANumber` (in `:msc-core:repoChecks`) fails when two files in
   `msc-docs/docs/adr/` share a number, naming both. The two 0056 files stay, allowlisted by file name in
   `OLD_CLASHES`: many docs, `CLAUDE.md` included, cite "ADR 0056", and renumbering one would make those citations
   ambiguous in history.

## Consequences

A clash between branches is caught when the number is picked, or at worst turns main red at the merge that makes it.
Two builders who pick a number in the same minute can still clash; the check catches that on main. A new entry in
`OLD_CLASHES` needs a reason in an ADR.
