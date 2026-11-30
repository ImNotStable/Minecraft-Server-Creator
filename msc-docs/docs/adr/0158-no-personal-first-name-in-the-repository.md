# ADR 0158: The repository never names the Operator by first name

Status: accepted, 2026-11-30. Decided by Claude, on the Operator's order through the Director: remove the Operator's real
first name from the project.

## Context

The repository is public. CLAUDE.md, the `.claude` rules, skills and hooks, 100 ADRs and docs, and two code comments
credited the Operator by first name (177 places in 110 files). The commit author rule already uses the public
`ImNotStable` noreply identity, so the real name added nothing.

## Decision

1. Every mention is now "the Operator" (possessives and sentence starts adjusted). The commit author rule is unchanged.
2. `NoPersonalNameTest` (msc-core, in `repoChecks`) fails when that name appears in any text file of the repository,
   any case. It spells the name in two pieces so it does not match itself. Its set (`operatorName`) skips build output,
   IDE and run folders and `CLAUDE.local.md` (untracked).
3. The seven `GRAPH_REPORT.md` files under `msc-templates/src/main/stdlib-graphs/` call graphify's "God Nodes" section
   "Hub nodes". `scripts/stdlib-graph.sh` applies the rename when it writes them, so a regeneration keeps it.

## Consequences

New text names the role, not the person. Git history keeps the old name (no rewrite). Graphify's own output still says
"God Nodes"; only our copies change.
