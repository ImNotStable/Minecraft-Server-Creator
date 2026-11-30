# ADR 0128: Path-scoped rules, project skills and deterministic checks for Claude Code sessions

Status: accepted, 2026-11-28. Decided by Claude. The Operator asked for research on optimising this repository for Claude
agents ("primarily focusing on Claude agents because that's all I use"): tools people recommend for this kind of
project, how to format files and documentation, and to follow through on what is useful. Builds on ADR 0055, 0116,
0120 and 0127.

## Context

graphify, ponytail, Serena, the quiet Gradle hook and the graphify guard were already in place (ADR 0055, 0116, 0120),
and ADR 0127 rewrote `CLAUDE.md`. Sources read: the official Claude Code docs (memory and rules, skills, hooks,
permissions, best practices, code-intelligence plugins), the O'Reilly piece "Coding agents love decision records",
Bilgin Ibryam's survey of agent Markdown formats, the `jdtls-lsp` and zircote `java-lsp` plugin pages, a rules-system
guide, and the two Minecraft-source MCP servers (`@mcdxai/minecraft-dev-mcp`, `mcdev-mcp`).

What the sources agree on, and what this repository lacked:

- `CLAUDE.md` should hold only what every session needs; area knowledge belongs in `.claude/rules/` with `paths:`
  (loaded when a matching file is read or edited) and procedures in skills (only the description is in context until
  used). Here everything sat in the root file, and no rule or skill existed.
- Agents treat accepted ADRs as binding, so a superseded record must say so in its own status. ADR 0103 and 0106
  superseded parts of ADR 0066, 0075, 0077, 0079, 0082 and 0083, whose status lines still said only "accepted": a
  session reading ADR 0077 alone would look for a `roof` step that no longer exists.
- Rules written in `CLAUDE.md` ("every change comes with tests") hold better as a deterministic hook than as prose.
- Guessing a Minecraft method signature costs a failed build; Minecraft-source MCP servers exist, but Loom already
  decompiles the server for `msc-agent-fabric` (`genSources`, about a minute, into the ignored `.gradle/`).
- Checked in the process: the quiet Gradle hook rewrote `./gradlew` mentions inside heredocs and quoted text, so a
  session writing these docs got `bash ".../gradlew-filter.sh" ./gradlew -q` pasted into them.

## Decision

1. Path-scoped rules in `.claude/rules/`: `adr`, `build`, `tests`, `from-scratch`, `agents`, `claude-setup`. Area
   detail moved there from `CLAUDE.md` (repo inputs, library and build-logic detail, ADR mechanics); the
   non-negotiable rules (from scratch, EULA, tests, autonomy) stay in the root. Verified in a cloud thread: a rule
   loads on the first Read of a matching file, even though the session started outside the checkout.
2. Project skills in `.claude/skills/`: `adr` (with `next-adr-number.sh`, which reads every local and remote branch),
   `ship` (checks, ponytail review, the Operator as author, push with retries, Gitea hand-over) and `minecraft-source`
   (with `mc-source.sh`: `find`, `grep`, `show` over the Loom-decompiled server classes; local reference only, never
   copied into the repository). Cloud threads find them too: Claude Code discovers `.claude/skills/` in the checkout
   once the session works there, so they need no copy in the user folder (a first try linked them and listed each
   skill twice).
3. ADR status convention: `Supersedes [ADR NNNN](...)` on the new record, `Superseded by` or `Partly superseded by
   [ADR NNNN](...): <what is gone>` on the old one. `DecisionsIndexTest` now also fails when an ADR has no `Status:`
   before its first section or when a superseded ADR isn't marked. The six unmarked ADRs above are marked.
4. A Stop hook, `tests-check.sh`: when production code changed on the branch (committed since `origin/main`, staged,
   unstaged or new) and no test file did, it asks once per set of files to add a test or say why none is needed.
   Registered in `.claude/settings.json` and, for cloud threads, by `agent-tools.sh`.
5. `gradle-quiet.sh` leaves heredocs and quoted mentions alone. `hooks-selftest.py` checks both hooks (12 cases).
6. Left out, with reasons in `agent-efficiency.md`: the `jdtls-lsp` and `java-lsp` plugins (Serena already runs JDTLS
   for this build; not in cloud; Java 25 not listed), a formatter hook (no formatter configured, a repo-wide reformat
   would conflict with every branch), Minecraft-source MCP servers (Loom covers it), Context7, `AGENTS.md`.
7. A permissions allowlist (`Bash(./gradlew *)`, `Bash(graphify *)`, read-only git, the two skill scripts; deny
   `git push --force`/`-f` and `git config`) cuts prompts on the PC. Auto mode refused a session granting itself
   permissions, so it went in only after the Operator approved it ("Sure.", 2026-11-28), in `.claude/settings.json`.

## Consequences

- Root `CLAUDE.md` is 98 lines; area rules cost context only in sessions that touch their area.
- New ADRs get numbers that don't collide across parallel threads, and superseded decisions are visible where an agent
  reads them.
- The Stop hook can ask about a change that truly needs no test (a rename); the session then says why, once.
- `mc-source.sh` needs Loom's decompile on first use (about a minute) and covers Minecraft's server classes only; Paper
  and Minestom are read from their jars or Javadoc.
- `hooks-selftest.py` is not part of the Gradle build (it needs Python and bash); run it after changing a hook.
