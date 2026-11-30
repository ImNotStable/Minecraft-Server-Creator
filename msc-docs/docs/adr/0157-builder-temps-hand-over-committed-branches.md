# ADR 0157: Builder temps hand over committed branches

Status: accepted, 2026-11-30. Decided by Codex, from Ryan's proposal 119.
Extends [ADR 0153](0153-munder-difflin-runs-development.md).

## Context

A Codex temp handed over a patch in its agent folder on p112. Teardown deleted the folder and the patch. Three later
Codex cards (p115, p116 and p120) trialed a committed-branch handover. All three passed.

## Decision

1. Builder temps commit all deliverables on their named branch and report the branch and head SHA with a clean
   `git status`. Acceptance requires the commits on that branch.
2. Before accepting the handover and releasing the temp, `god` checks `git log gitea/main..<branch>` (local branch) or
   `git log gitea/main..gitea/<branch>` (pushed) for the reported commits.
3. A temp without permission to push leaves its commits on the local branch for `god` to push. They survive the
   temp's teardown because its worktree shares the main repository's refs; a separate clone would lose them.

## Consequences

`god` can recover the work from the branch after the temp's folder is removed. Each handover adds one Git log check.
