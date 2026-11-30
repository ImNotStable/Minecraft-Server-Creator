# ADR 0153: Munder Difflin runs MSC development on Flux, on every engine, with a deputy for usage limits

Status: accepted, 2026-11-29. Decided by Claude, on the Operator's ask ("pausing is unacceptable", use every AI provider
on Flux, keep usage low).

## Context

Munder Difflin 0.5.10 (a desktop app that runs coding agents as a team under a manager agent) is installed on Flux
with its workspace in the main checkout (`hive/`, `roster.json`, `worktrees/`, all untracked). Its manager "Michael"
(`god`, Claude Opus 5.5) and the proposer "Ryan" had merged pull requests up to #159, then sat idle for over five
hours: one card waited on the Operator, the floor heartbeat was off and nothing woke the manager. Every lasting agent ran
on Claude Code, so one usage limit would stop the whole floor.

The app already reads each engine's limits (`md-limits`: percent used and reset time per window, for Claude Code,
Codex and Antigravity) and lists engines (`md-models`). On 2026-11-29 Claude Code, Codex (ChatGPT sign-in) and
Antigravity were signed in; Copilot, Gemini CLI, Qwen and OpenCode were installed with sign-in unknown. Codex's CLI
default on Flux is `gpt-6.2-astra` at `ultra` effort.

Before this, work outside Claude ran as detached shell lanes started by hand (`Start-Process` Git Bash running
`codex exec` or `agy`, the benchmark and review loops of ADR 0109 and 0110). None was running on 2026-11-29.

## Decision

1. Munder Difflin is the one runner for autonomous MSC development on Flux. The detached Codex and Gemini lanes are
   not used for development any more. Benchmark lanes (ADR 0109, 0118) stay paused and, when resumed, stay separate.
2. A mission "Keep work moving" goes to the manager every 30 minutes with the standing orders: never an idle floor, a
   card that needs the Operator gets an ASK ME while other cards go on, `md-limits` before every dispatch.
3. Builders are spread over engines in this order: Codex (`gpt-6.2-sol`, `-c model_reasoning_effort=medium`;
   `gpt-6.2-astra` for hard design work), Antigravity (Gemini), Claude (Sonnet 5.5; Opus only for the manager and
   Ryan), then Copilot, Gemini CLI, Qwen and OpenCode as reserves.
4. An engine at 80% of a window or more gets no new work; its reset time is noted and it is used again after the
   reset. A temp that dies on a limit is restarted at once on another engine from its branch.
5. A deputy "Dwight" (lasting agent on Antigravity) gets a mission "Deputy watch" every hour. It does nothing while the
   manager was active in the last 45 minutes and Claude Code is under 95%; otherwise it dispatches cards from
   `hive/tasks.json` under the manager's rules until the manager is back.
6. The hard rules of `CLAUDE.md` are in every standing order: from scratch, commit author, no force-push, ADRs
   instead of questions, graphify and ponytail, no EULA commit, Gitea as home. The Operator is asked only for sign-ins
   and paid plans.
7. Agents on other engines get the same tools as Claude Code: `AGENTS.md` sends them to `CLAUDE.md` and states the
   graphify and ponytail rules; Serena is registered per project in `.codex/config.toml` (Codex) and
   `.agents/plugins/serena/` (Antigravity). The msc tools stay per playtest folder, as `README.md` describes. Every
   report ends with a line naming the tools used or unreachable.
8. The settings live outside the repository: missions in the app's floor `config.json` (a copy from before the change
   is beside it as `config.json.bak-2026-11-29`), the deputy in `roster.json`. Nothing of Munder Difflin is committed.

## Consequences

- A Claude limit no longer stops work: builders already run elsewhere, and the deputy takes over dispatch within an
  hour. The manager is woken every 30 minutes, so a quiet floor lasts at most that long.
- Cost: one manager turn per 30 minutes and one small deputy turn per hour even when nothing is wrong.
- Left out: moving the manager itself to another engine (the app has one `godProvider`, changed by hand in Settings),
  and a second deputy. If Claude Code and Antigravity are both at their limit at once, dispatch waits for the earlier
  reset; builders already running go on.
- Watch: the reserve engines are untested here; the deputy on a Gemini model is a weaker dispatcher than the manager;
  Codex Plus has a small 5 hour window (it was at 100% once on 2026-11-29).
