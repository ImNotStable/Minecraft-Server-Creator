# Agent efficiency: fewer tokens per task

How Claude sessions on this repo keep token use down, which tools are set up for it, and what was looked at and
left out. Decision records: [ADR 0055](adr/0055-agent-efficiency-tooling.md),
[ADR 0116](adr/0116-cloud-agent-tools-and-quiet-gradle.md) (cloud threads, quiet Gradle, required use),
[ADR 0128](adr/0128-claude-code-rules-skills-and-checks.md) (rules, skills, the tests Stop hook). This is a standing task: when a
session finds a tool or habit that saves tokens, it checks it against the rules at the end and adds a row here.

## In use

| Tool | What it does | Where it is set up |
|------|--------------|--------------------|
| ponytail | Claude Code plugin. A SessionStart hook turns on "smallest complete change" mode; `/ponytail-review`, `/ponytail-audit`, `/ponytail-debt`. About 640 tokens per session | PC: user settings (`enabledPlugins`, marketplace `DietrichGebert/ponytail`). Cloud: `agent-tools.sh` installs it at user scope |
| graphify | Code graph of the repo (AST only, no API key). `graphify query --budget 800`, `explain`, `path`, `affected` return a scoped subgraph instead of a pile of grep hits and whole files; `graphify section "<heading>"` prints one section of a long doc | PC: CLI, graph in the main checkout's `graphify-out/`. Cloud: `agent-tools.sh` installs a pinned version and builds the graph in the checkout (about 25 s) |
| Cloud setup | The cloud environment's setup script runs `.claude/hooks/session-start.sh` before Claude starts: JDK 25, Gradle warm-up, then `agent-tools.sh`, which also copies this repo's hooks into the user settings because threads start outside the checkout and never load `.claude/settings.json` | Environment setup script (claude.ai, Default environment); `.claude/hooks/agent-tools.sh`, `user-hook.sh` |
| Serena | Semantic Java tools over JDTLS: a file's outline, one symbol's body, exact references, renames. Which tool when: CLAUDE.md's Token rules table | The Operator's claude.ai plugin (cloud and desktop sessions); `.claude/settings.json` enables `serena@claude-plugins-official` for CLI sessions in the repo. `agent-tools.sh` sets the Java import up for this build ([ADR 0120](adr/0120-tool-choice-rules-and-serena.md)); `.serena/project.yml` |
| Quiet Gradle hook | Adds `-q` to `./gradlew` runs; failures, warnings and failed tests still print. `MSC_GRADLE_VERBOSE=1` opts out | `.claude/hooks/gradle-quiet.sh` |
| graphify guard hook | Before a Grep, a search command, or a Read/Glob of source, adds a short note pointing at the graph with the nodes it already has for that call. Advisory, never blocks, at most 5 notes per agent | `.claude/hooks/graphify-guard.sh`, registered in `.claude/settings.json` |
| Path-scoped rules | `.claude/rules/<area>.md` with `paths:` globs: area knowledge (ADRs, build files, tests, from-scratch files, agents, the Claude setup) loads only when a session reads or edits a matching file, so root `CLAUDE.md` stays short. Verified in a cloud thread: a rule loads on the first Read of a matching file | `.claude/rules/` ([ADR 0128](adr/0128-claude-code-rules-skills-and-checks.md)) |
| Project skills | `adr` (next free number across branches, file, decisions.md row), `ship` (checks, review, author, push, Gitea hand-over), `minecraft-source` (search and print Minecraft's classes, decompiled locally by Loom, instead of guessing a signature). Only each description sits in context until one is used | `.claude/skills/`; cloud threads discover them in the checkout |
| Tests Stop hook | When a session stops with production code changed on its branch and no test file changed, asks once to add a test or say why none is needed | `.claude/hooks/tests-check.sh`; self-check `python3 .claude/hooks/hooks-selftest.py` |
| Permissions allowlist | `allow` for `./gradlew`, `graphify`, read-only git and the skill scripts; `deny` for force pushes and `git config`. Fewer prompts on the PC | `.claude/settings.json` `permissions` (the Operator approved, ADR 0128) |
| Deferred tool loading | MCP tool schemas load only when used | User settings `ENABLE_TOOL_SEARCH` |
| MSC's own output caps | msc tools cap their results and ask for a narrower request instead of more characters | msc-core (`Budget`, `Output`) |

The guard finds the graph from a worktree too: it resolves the main checkout through `git rev-parse
--git-common-dir` and sets `GRAPHIFY_OUT`. Where graphify or the graph is missing (cloud sessions, a fresh clone)
it does nothing. In the cloud the graph is in the checkout itself. From a worktree, pass the graph to the CLI yourself:

```bash
graphify query "how does the pack host stop" --graph "<main checkout>/graphify-out/graph.json"
```

Refresh the graph from the main checkout after merges (about a minute, no API cost):

```bash
graphify update .
```

If an update fails, `agent-tools.sh` logs the last error line; broken tool environments are cleaned with uv before reinstalling.

## Pick the model by task

From the first reel looked at for this page (a per-task model guide, November 2026). The point is that price
follows the model tier, so match the tier to the task, not to habit. As it applies here:

| Task | Model | How in this repo |
|------|-------|------------------|
| Finding code, renames, boilerplate | Haiku | `Agent` with `subagent_type: Explore` and `model: haiku`; ask graphify first |
| Building a module feature, writing tests | Sonnet | Thread sessions for routine module work |
| Planning a feature, a security change (agent link auth, pack hosting) | Opus or Fable, high effort | The session's own model; Plan subagent for a second plan |
| A bug that resists two tries | Opus, max effort | Ask the Operator to raise effort; never set it on your own |
| Review | Opus, in a session that did not write the code | `/code-review`, `/ponytail-review` in a fresh session |

## Habits that save the most

- Ask the graph before grepping: `graphify query` or `explain` first, then read only the lines it names (Read with
  `offset` and `limit`).
- Send wide reads to a subagent and keep only its conclusion. Don't run the same search yourself afterwards.
- Run one module's tests (`./gradlew :msc-core:test --tests '*PackHost*'`), not the whole build, until the end.
  Add `-q` when only failures matter.
- Narrow msc tool calls (a smaller world slice, `server_logs mode=triage`) rather than raising `maxChars`.
- Start a new session, or `/compact`, when the task changes; a long transcript is paid for on every turn.
- Keep CLAUDE.md short and put long how-tos in docs like this one, which a session reads only when it needs them.
- Read one section of a long doc, never the whole of `plan.md` (55 KB), `tools.md` (87 KB) or `GRAPH_REPORT.md`
  (67 KB): `graphify section "<heading>"`, or grep, then Read with `offset` and `limit`.

## Looked at and left out

| Candidate | What it is | Why not now |
|-----------|-----------|-------------|
| "Gatekeeper" mod (second reel) | A PreToolUse hook that stops wasteful calls | Adopted in the form above: the graphify guard. A hook that blocks calls would also stop legitimate reads |
| "Claude plans with Claude" (second reel) | One session plans, another builds | Already here: plan mode, the Plan subagent, and the coordinator handing threads a plan |
| Live agent dashboard (second reel; e.g. Claude Code Agent Monitor) | A local web page fed by hooks on every tool call | The desktop app already shows each session and workflow live; another hook on every call costs time for nothing new |
| rtk, snip, chop, claude-compress | Rewrite each Bash command to compress its output | Bash only (sessions here run PowerShell too, and Read and Grep are not covered), lossy, and a third-party binary rewriting every command. Gradle was the one big source; the quiet Gradle hook covers it with one flag Gradle itself honours (ADR 0116) |
| graphify MCP server (`graphify-mcp`) | The same graph queries as MCP tools | The CLI through Bash answers the same questions; an MCP server adds instructions to every session |
| Bundling graphify or ponytail with MSC, or recommending them to MSC's agents | Scaffolded projects would ship or suggest them | A server project is small and written in one session; MSC's own tools already answer the questions; ponytail pushes against rich from-scratch building (ADR 0106). [ADR 0116](adr/0116-cloud-agent-tools-and-quiet-gradle.md) |
| sqz, julius (API proxies) | Route all API traffic through a local proxy that trims it | Every prompt and secret would pass through third-party code |
| Cloudflare Code Mode (reel, 2026-11-20) | MCP server lists only `search` and `execute`; the model writes a script against a typed API that runs in a sandbox | msc's 35 tools are about 4,100 tokens and already deferred; batches already exist (`build_batch`, `dev_cycle`). A JS sandbox in the Java server is a new trust boundary for little gain. [ADR 0058](adr/0058-no-code-mode-mcp-server.md) |
| graphify's own project install (`graphify install --project`) | Same hooks plus a skill and a CLAUDE.md section | Its hooks look for `graphify-out/` in the working folder, which worktrees don't have, so they never fired here; the skill mostly covers LLM extraction, which needs an API key this PC doesn't use |
| Code-intelligence plugin `jdtls-lsp` (official marketplace) | Diagnostics after every edit and an `LSP` tool, via a `jdtls` on PATH | Serena already runs JDTLS with this build's Gradle settings (ADR 0120); a second JDTLS doubles memory and import time, the plugin doesn't start in cloud sessions, and its page lists Java up to 24, not 25. Revisit if Serena goes |
| zircote `java-lsp` plugin | JDTLS plus hooks that run google-java-format, a Maven/Gradle compile and Checkstyle on every `.java` edit | A Gradle compile per edit is slow on this monorepo, and the repo has no formatter or Checkstyle config to enforce |
| Formatter hook (Spotless, google-java-format) on Edit/Write | Reformat each edited file | No formatter is configured; adopting one reformats every module in one diff that conflicts with every open branch. `-Xlint:all -Werror` already catches what matters |
| Minecraft source MCP servers (`@mcdxai/minecraft-dev-mcp`, `mcdev-mcp`) | Decompile and search Minecraft classes as MCP tools | Node servers from single maintainers, mcdev-mcp is client-only; Loom already decompiles the server for `msc-agent-fabric`, so the `minecraft-source` skill reads that with no new dependency |
| Context7 MCP | Current library docs on request | Sends queries to a third party, and Paper, Fabric and Minestom docs change less than their jars, which are already local (`javap`) |
| `AGENTS.md` | Tool-neutral instructions file | The Operator uses Claude Code only; `CLAUDE.md` plus rules is the native form |

## Adding a tool

A tool goes in when it saves tokens on the work this repo does, runs on Windows and in the cloud (or is a no-op
where it can't run), sends nothing to a third party, and needs no new library in `gradle/libs.versions.toml`
unless the build itself uses it. Record it in the tables above and in ADR 0055, or a new ADR if it changes a
decision.
