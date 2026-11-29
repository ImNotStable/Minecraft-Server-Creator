# Architecture decision records

One file per decision: `NNNN-title.md`. A title line `# ADR NNNN: <the decision>`, a status paragraph
(`Status: accepted, YYYY-MM-DD.`, who decided, and what it supersedes), then Context, Decision, Consequences.
The index is the Decisions table in [decisions.md](../decisions.md).

- Accepted ADRs bind current work. When a later ADR replaces all or part of one, the old ADR's status paragraph says
  `Superseded by [ADR NNNN](...)` or `Partly superseded by [ADR NNNN](...): <what is gone>`, so a reader of the old
  record alone doesn't follow a dropped decision. `DecisionsIndexTest` checks this and the decisions.md rows (ADR 0128).
- Keep each record current and short; git holds its history.
- Agents: the `adr` skill in `.claude/skills/` takes the next free number across branches and writes the file and the
  decisions.md row.
