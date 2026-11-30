---
name: adr
description: Use when a notable decision needs recording in this repository (a design choice, a policy, a rule from the Operator, a tool adopted or left out). Takes the next free ADR number across all branches, writes msc-docs/docs/adr/NNNN-title.md in the house shape, adds the decisions.md row, marks superseded ADRs, and runs DecisionsIndexTest.
---

# Record a decision (ADR)

The Operator hands decisions over: decide, then record the notable ones here instead of asking. Format rules live in
`.claude/rules/adr.md` (they load when you open an ADR).

1. Number: `bash .claude/skills/adr/next-adr-number.sh`. It fetches gitea (where open branches live), then checks the
   working tree and every local and remote branch. Without gitea (cloud sessions) it falls back to origin's `main` and
   says so: then say in your reply that the number may clash with an open branch. `DecisionsIndexTest` fails when two
   ADR files share a number.
2. File: `msc-docs/docs/adr/NNNN-<short-kebab-title>.md`:

   ```markdown
   # ADR NNNN: <the decision, as a short sentence>

   Status: accepted, YYYY-MM-DD. Decided by Claude, on the Operator's ask ("<his words, if they set the rule>").
   <Supersedes [ADR NNNN](NNNN-x.md) ... when it replaces one.>

   ## Context

   What was true, what was measured, what was asked. Facts with numbers and file names.

   ## Decision

   What is done now, as numbered points if several. Name classes, tools, files, flags.

   ## Consequences

   What gets better, what it costs, what is left out and why, what to watch.
   ```

   Wrap at 120 columns. Keep it short: one screen is typical, three is long.
3. Superseding: for every ADR it replaces in whole or part, add to that ADR's status paragraph `Superseded by
   [ADR NNNN](NNNN-x.md).` or `Partly superseded by [ADR NNNN](NNNN-x.md): <what is gone>.`
4. Index: add a row to the Decisions table in `msc-docs/docs/decisions.md` (find the last row with
   `grep -n "adr/0" msc-docs/docs/decisions.md | tail -n 2`, then Edit after it):
   `| <Topic> (YYYY-MM-DD) | <decision in one line> | [ADR NNNN](adr/NNNN-x.md) |`
5. Check: `./gradlew :msc-core:repoChecks --tests '*DecisionsIndexTest*'`.
6. Commit the ADR with the change it records, crediting the Operator as the `ship` skill says.
