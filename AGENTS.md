# Agents other than Claude Code (Codex, Antigravity, Gemini CLI, Copilot, ...)

Read `CLAUDE.md` in this folder first and follow all of it: it is the project's rule file for every agent. This file
only adds what Claude Code gets from its plugins and hooks and you do not.

- **Area rules.** Claude Code loads `.claude/rules/<area>.md` when it opens a matching file; you do not. Before editing an
  area, read the matching rule file (adr, build, tests, from-scratch, agents, claude-setup).
- **Gradle output.** Claude Code's hook adds `-q`; you add it yourself, and grep long output instead of printing it.
- **graphify** is a command on PATH. Before you grep or open files to find something, run
  `graphify query "<question>" --budget 800`; for the reach of a change, `graphify affected "<name>"`. In a worktree
  add `--graph "<main checkout>/graphify-out/graph.json"`. If the command fails, say so in your report.
- **ponytail** (a Claude Code plugin you do not have) means: the smallest change that fully solves the task. Reuse
  what the codebase has, then the standard library, then an installed dependency. No new abstraction, option or
  dependency nobody asked for. Never cut tests, validation, error handling or anything the task asked for. New logic
  comes with a test.
- **Serena** (symbol lookups in Java) is set up for you in this repository: Codex reads `.codex/config.toml`,
  Antigravity reads `.agents/plugins/serena/`. Its tools may sit behind tool search; the first Java call takes one to
  three minutes. Use it as `CLAUDE.md`'s token rules say. If it fails, say so in your report.
- The **msc** tools are for building a Minecraft server with MSC (playtests and dogfooding), not for editing this
  repository. In a playtest folder register the launcher as `README.md` says ("Codex, Gemini CLI and other MCP
  clients"); for Antigravity put it in that folder's `.agents/plugins/msc/`.
- End your report with one line: which of graphify, ponytail, Serena and msc you used, and which were unreachable.
- **Builder handover.** Commit all work on the named branch and report the head SHA with a clean `git status`. See [ADR 0157](msc-docs/docs/adr/0157-builder-temps-hand-over-committed-branches.md).
