# Minecraft Server Creator (MSC)

A toolset that helps an AI build custom Minecraft servers: an MCP server (msc-core) plus an agent inside each dev
server. One Gradle monorepo. The plan is `msc-docs/docs/plan.md`, decisions are in the Decisions table
(`msc-docs/docs/decisions.md`) and in `msc-docs/docs/adr/`, the core-to-agent contract is `msc-protocol` (`Ops`, `Events`, messages; `msc-docs/docs/protocol.md`).

## Modules

- `msc-core`: the MCP server (tools, guides, review checks, `installMsc`). `msc-process`: server process control,
  RCON, `server.properties`. `msc-renderer`, `msc-textures`, `msc-bot`: rendering, textures and packs, headless test
  player. `msc-bench`: benchmark runner. `msc-plugin`: the Claude Code plugin. `msc-docs`: plan, ADRs, tool catalogue.
- Agents: `msc-agent-common` (platform-neutral half), `msc-agent-paper`, `-fabric`, `-neoforge`, `-forge`, `-minestom`.
  `msc-agent-vanilla` is not a module: a source folder the Fabric, NeoForge and Forge agents compile in (ADR 0027).
- Scaffolding: `msc-templates` (starter project per platform; each has its own `CLAUDE.md` for the AI using MSC) and
  the standard library shipped in scaffolded projects: `msc-stdlib` plus `msc-stdlib-<platform>` adapters;
  `msc-stdlib-vanilla` is a source folder compiled into the Fabric, NeoForge and Forge adapters (ADR 0066).

## Build and test

- Java 25 (Gradle downloads it if missing), Gradle 9.9 wrapper, Kotlin DSL. Cloud sessions: build with
  `JAVA_HOME=/opt/jdk25`, installed by `.claude/hooks/session-start.sh` (ADR 0038).
- `./gradlew :msc-core:test` for one module (use this while working); `./gradlew build` builds and tests everything.
  msc-core's repository-wide checks (`FromScratchTest`, `DecisionsIndexTest`, `LicenseNoticesTest`,
  `DocumentedCommandsTest`, ...) run in `./gradlew :msc-core:repoChecks`, part of `check`.
- Versions live only in `gradle/libs.versions.toml`; shared build setup is in `build-logic/` convention plugins.
- `-Xlint:all -Werror`: fix warnings, don't suppress them broadly.

## Rules

- **From scratch (ADR 0106, non-negotiable).** MSC gives the AI general primitives, guidance and quality review checks,
  never prefabs, presets, one-line builders, canned templates or stock assets (builds, interiors, landforms, textures,
  models, themes, sounds, canned text, sample code). Remove any you find. For better output, strengthen a guide
  (`msc-core/src/main/resources/io/github/imnotstable/msc/core/guides/`) or a review check, not a generator.
  `FromScratchTest` fails on new preset steps, options and stdlib constants; an allowlist entry needs a reason in an ADR.
- **EULA.** Never accept the Minecraft EULA by default or commit an acceptance. It is an explicit opt-in
  (`installMsc -Pmsc.acceptEula=true` or `acceptEula=true` when the user says yes; see `TERMS.md`). Never ship Mojang
  code or assets.
- **Code.** Package root `io.github.imnotstable.msc.<module>` (e.g. `...msc.agent.paper`). Prefer records and small
  classes. Every change comes with tests (JUnit 6 + AssertJ); keep test output short.
- **Libraries.** None without a catalog entry and a row in `THIRD-PARTY-NOTICES.md`; Apache-2.0 compatible.
- **Decisions.** A notable decision gets an ADR in `msc-docs/docs/adr/` and a row in `decisions.md`: use the `adr` skill.
  Accepted ADRs bind; superseded ones say so in their status line.
- **Autonomy.** The Operator hands over build and design decisions: decide, record notable ones in an ADR, don't ask.

## Area rules and skills (ADR 0128)

- `.claude/rules/*.md` load when you read or edit a matching file: `adr` (decision records), `build` (build files,
  libraries, repo inputs), `tests`, `from-scratch` (templates, stdlib, textures, guides), `agents` (agents and the
  protocol), `claude-setup` (this file, hooks, skills).
- Skills: `adr` (record a decision), `ship` (checks, review, commit, push, hand over for Gitea), `minecraft-source`
  (read Minecraft's own classes, decompiled locally, instead of guessing a signature).
- A Stop hook asks once when production code changed without a test change.

## Token rules (required, ADR 0055, ADR 0116, ADR 0120)

Every byte a tool returns stays in context for the rest of the session. Use the cheapest tool that answers, in this
order. If graphify, Serena or ponytail is missing, say so in your reply instead of silently working without it.

| You need | Use | Not |
|----------|-----|-----|
| Where a feature or concept lives, how parts connect | `graphify query "<question>" --budget 800` | grep for guessed words, reading files to find out |
| What a change to X can break (impact radius) | `graphify affected "X"`; `graphify path "A" "B"` | Serena reference chains |
| One section of a long doc (`plan.md`, `tools.md`, guides) | `graphify section "<heading>"`, or grep then Read `offset`/`limit` | Reading the doc whole; `GRAPH_REPORT.md` ever |
| What is in a Java file | Serena `lsp.get_symbols_overview(path, depth=1)` | Read of the whole file |
| The code of a known class or method | Serena `lsp.find_symbol("Class/method", include_body=True)`, or Read with `offset`/`limit` at a line graphify gave | Read of the whole file |
| Callers of a method with a unique name | `grep -rn "name(" --include=*.java` (Grep, `head_limit`) | Serena (slower, same answer) |
| Callers of a common or overloaded name (`close`, `run`, `register`, `of`) or one overload | Serena `lsp.find_referencing_symbols(..., max_answer_chars=4000)` | grep (floods with unrelated hits) |
| Rename or delete a symbol across modules | Serena `lsp.rename_symbol` / `lsp.safe_delete_symbol` | Hand edits in many files |
| Exact text: strings, config keys, messages, Kotlin DSL, Markdown | Grep with `-l` or `head_limit` | graphify or Serena |
| Small edit | Edit | Serena `replace_symbol_body` (re-sends the whole body) |

- **Serena** costs about 2.5k tokens to start and 1 to 3 minutes for its Java import: use it when a task needs two or
  more symbol lookups in Java, not for a one-off. Never run its onboarding or write Serena memories. Pass
  `max_answer_chars` on reference searches.
- **ponytail**: the smallest complete change; `/ponytail-review` before a PR. It never cuts tests, error handling or
  what the task asked for.
- **Plain, short output.** Gradle: a hook adds `-q` (failures and warnings still print); `MSC_GRADLE_VERBOSE=1` only
  when you need task output. Elsewhere: `git log --oneline`, `git diff --stat` before a full diff, `curl -sS`, and
  `| tail -n 40` or a grep on anything long. Never print a whole log, build report or JSON file; grep it.
- **Subagents** get these rules in their prompt and return a conclusion, not file dumps.
- **Where the tools are.** Locally, `graphify-out/` in the main checkout (from a worktree pass `--graph` with that
  checkout's `graphify-out/graph.json`; refresh with `graphify update .`). Machine-specific notes go in an untracked
  `CLAUDE.local.md` (ADR 0125). Cloud: the environment's setup script runs `session-start.sh`, whose `agent-tools.sh`
  installs graphify and ponytail, builds the graph and configures Serena. More: `msc-docs/docs/agent-efficiency.md`.

## Git and where work happens (ADR 0063, ADR 0127)

- Gitea (on the Operator's LAN) is the working home: branches, pull requests, most CI, Renovate. GitHub carries only
  `main`, releases and the wiki, mirrored from Gitea; pull requests on GitHub are off. A merge needs Linux CI green;
  Windows red does not block (ADR 0056).
- Work on a branch in small commits with clear messages, never directly on `main`. Cloud sessions can't reach Gitea:
  push the branch to GitHub and say so, so it can be mirrored to Gitea for the PR.
- Credit the Operator on every commit, without changing git config (ADR 0129). On his machines (Flux, omen):
  `git commit --author="ImNotStable <51060503+ImNotStable@users.noreply.github.com>"`. In cloud sessions, whose commits
  are signed with Claude's key, leave `--author` out and add the trailer
  `Co-Authored-By: ImNotStable <51060503+ImNotStable@users.noreply.github.com>` instead.
- No force pushes, no history rewrites.
- Shared files (`settings.gradle.kts`, `gradle.properties`, `gradle/`, `build-logic/`, `msc-protocol/`, this file)
  affect every module: change them only when the task needs it, in their own commit, and check open branches for a
  conflicting change first. Other work stays inside its own `msc-*` folder.
