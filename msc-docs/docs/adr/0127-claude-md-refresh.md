# ADR 0127: CLAUDE.md matches how work happens now

Status: accepted, 2026-11-28. Decided by Claude; the Operator asked for the repository's CLAUDE.md to be improved.

## Context

Every claim in `CLAUDE.md` was checked against the build, the hooks and the ADRs. Most held (Java 25, Gradle 9.9.2,
`-Xlint:all -Werror`, `msc.repo-inputs`, the quiet Gradle hook, the graphify commands, `FromScratchTest` in msc-core's
`repoChecks`). Three things were wrong or missing:

- **Git.** "Commit to `main`" contradicts how work has run since ADR 0056 and ADR 0063: branches and pull requests on
  Gitea, GitHub carrying only `main`, releases and the wiki, and cloud sessions pushing branches to GitHub for a mirror.
- **Ownership.** "Only the foundation thread changes shared files" (ADR 0001, ADR 0029) names a thread that no longer
  exists; since the campaign, task threads have changed `build-logic/`, the catalog and this file under their own ADRs
  (ADR 0106, 0115, 0116).
- **Missing rules agents kept rediscovering**: the module map (the stdlib modules and the two source folders that are
  not Gradle modules), the EULA opt-in, the library-notice rule, the ADR format and numbering, the commit author, and
  the Decisions-table check.

## Decision

1. `CLAUDE.md` gets a short module map, the build commands with the one-module command first and `repoChecks` named,
   a Rules section (from scratch, EULA, code, libraries, decisions, autonomy) and a Git section that describes Gitea as
   the working home, branch work, crediting the Operator on every commit without changing git config (how: ADR 0129), and no force pushes.
2. The foundation-thread rule is replaced: shared files change only when a task needs it, in their own commit, after
   checking open branches for a conflicting change. Module work still stays in its own folder.
3. An ADR takes the next number not used on `main` or on any open branch, since parallel threads open ADRs at once.
4. The token rules table (ADR 0120) is kept as it is; only the prose around it is shortened.

## Consequences

- CLAUDE.md grows by about 2 KB (all of it rules agents had to look up or ask for); agents stop committing to `main` or waiting on a
  foundation thread.
- `CONTRIBUTING.md` and `README.md` already say the same about Gitea, EULA and libraries, so nothing else changes.
- ADR 0001 and ADR 0029's ownership rules are superseded in practice by point 2.
