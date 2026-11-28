---
paths:
  - ".claude/**"
  - "CLAUDE.md"
  - "msc-docs/docs/agent-efficiency.md"
---

# Claude Code setup of this repository (ADR 0055, 0116, 0128)

- Root `CLAUDE.md` holds only what every session needs; keep it under 150 lines. Knowledge for one area goes in a
  `.claude/rules/<area>.md` with `paths:` (a YAML list of globs relative to the repository root), which loads when a
  session reads or edits a matching file. A procedure goes in a skill (`.claude/skills/<name>/SKILL.md`, a
  `description` that starts with when to use it, under 500 lines, scripts beside it).
- Cloud threads start outside the checkout, so `.claude/settings.json` doesn't load there: `agent-tools.sh` copies the
  hooks into the user settings behind `user-hook.sh`; a new hook goes in both places. Skills and rules need no copy:
  Claude Code finds `.claude/skills/` and `.claude/rules/` in the checkout once the session works in it.
- Hooks are advisory and fast (under a second, timeout 10): they add context, they don't block legitimate work. The
  Stop hook asks once per change set, never twice.
- Record a new tool, hook or rule in `msc-docs/docs/agent-efficiency.md` (In use, or Looked at and left out).
