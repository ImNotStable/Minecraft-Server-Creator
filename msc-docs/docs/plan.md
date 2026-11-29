# Minecraft Server Creator: MVP and post-MVP plan

Source of truth while planning: [shared plan doc](https://claude.ai/artifact/DLkdACibUcy9G29V9cjmUe). This file mirrors it as of 2026-11-10.

## Goal and success metrics

Minecraft Server Creator is a toolset an AI agent uses to develop custom Minecraft servers on any platform (Paper, Fabric, Minestom and others), so the work comes out better, faster and cheaper in tokens than an agent working without it. Beyond writing code, the agent must be able to build in the world, understand the 3D world it sees, and generate textures. Stack: Java 25, Gradle Kotlin DSL.

| Area | What we measure | How |
| --- | --- | --- |
| Quality | Tasks finished with a passing build and smoke test, first try | Benchmark task set, with and without the toolset |
| Speed | Wall-clock time and agent turns per task | Same benchmark run |
| Token usage | Tokens per task, and tokens per tool result | Token counts logged by the core per tool call |

Targets, set from the first full run (2026-11-12: 8 Paper tasks × 3 repeats per mode, claude-sonnet-4-6; [ADR 0004](adr/0004-bench.md)). The toolset is measured against the baseline in the same run:

| Area | First full run (baseline → toolset) | Target |
| --- | --- | --- |
| Quality | 24/24 → 24/24 passing (22/24 as scored; the 2 misses were a bench false negative, fixed) | Toolset passes every task the baseline passes, and the game task `game-sky-sprint` |
| Speed | Median 75 s → 49 s (−35%); median turns 12 → 10 | Median time at least 30% lower, and no task more than 10% slower (now: `world-find-block` +45%, `code-fix-startup` +9%) |
| Tokens | Median 210k → 205k (−2%); cost $8.47 → $4.67 (−45%) | Median tokens at least 20% lower and cost at least 40% lower, and no task more than 10% higher (now: `texture-ruby-item` +69%, `build-hut` +35%) |
| Tool results | `world_slice` 469 tokens per call, 7,048 of about 8,500 tool-result tokens | No tool above 300 tokens per call in the bench (roadmap R9) |

The big win is seeing the world: `build-mirror-copy` drops from 549 s and 1.3M tokens to 76 s and 130k. The gaps to close are where a tool replaced a cheap plain-file step (`texture-ruby-item`, `build-hut`) and finding blocks (`world-find-block`).

Latest full run (2026-11-21, main `c848018`, all 9 tasks × 3 repeats per mode, claude-sonnet-4-6; evidence on branch `claude/bench-r9-evidence`, `full-1121/20261121-023026`):

| Area | Baseline → toolset | Target met? |
| --- | --- | --- |
| Quality | 26/27 → 27/27; the toolset passes every task, `game-sky-sprint` included (the baseline missed one stair facing in `build-mirror-copy`) | Yes |
| Speed | 8 Paper tasks: median 106 s → 41 s (−61%); no task slower (Sky Sprint −7%) | Yes |
| Tokens and cost | 8 Paper tasks: median 249k → 150k (−40%), cost $8.85 → $3.62 (−59%). All 9: 261k → 170k, $16.73 → $11.77 (−30%), Sky Sprint being two thirds of the cost | Overall yes. Per task no: `texture-resource-pack` +29%, `code-config-motd` +11%, `game-sky-sprint` +42% tokens |
| Tool results | Largest `world_slice`, 162 tokens per call | Yes |

Under the stricter pack check (ADR 0062), the baseline's packs declared format 46, so `texture-resource-pack` regrades to baseline 0/3 and toolset 3/3 (baseline 23/27 overall).

Sky Sprint made no msc tool call in any toolset attempt, so its token gap is run-to-run spread plus the toolset's preamble, not tool cost; the toolset has no game-logic tool yet. Since the previous full run (2026-11-12, 8 Paper tasks: toolset 43 s, 192k tokens, $5.06) the runner moved attempts out of the repository, so `CLAUDE.md` no longer reaches the agent (#309), and the texture tasks got their own preamble (#72).

## Architecture

The AI talks only to `msc-core` over MCP. The core talks to a thin agent inside each running server over `msc-protocol` (local socket). A new platform means one new agent, not a new toolset.

```
AI agent (Claude Code)
        | MCP tool calls
     msc-core  ----------------> msc-renderer (post-MVP)
        | msc-protocol (local socket)
  +-----+--------------+------------------+
msc-agent-paper   msc-agent-fabric   msc-agent-minestom
   (MVP)            (post-MVP)          (post-MVP)
        \______ msc-agent-common (shared) ______/
```

## MVP scope (Paper, latest stable release)

1. Spec and protocol: tool catalogue with token budgets, core-to-agent protocol, Gradle KTS builds, CLAUDE.md conventions.
2. Server lifecycle: scaffold, download, start, build, deploy, hot-restart in one call; condensed logs; local API index.
3. Build in the world: set, fill, replace, copy/paste, undo, `.schem`/`.nbt` import and export, compact text structure format.
4. See the world (text views): layer slices as character grids, heightmaps, region summaries, all with size budgets.
5. Textures, basic (pixel art only, no image model): 16x16 palette grids to PNG, palette checks, resource pack build and serve.
6. Verify and measure: MockBukkit tests, RCON smoke test, first benchmark of 5 to 10 tasks.

## Post-MVP roadmap

1. Fabric agent.
2. Minestom agent.
3. Rendered views: top-down, isometric, first-person.
4. Deeper world understanding: rooms, walls, paths, structures, snapshot diffs.
5. Advanced textures: image-model option, models, animation, pack-wide checks.
6. Full benchmark in CI and distribution for other users.

## Modules

One monorepo; each module is a folder, later a Gradle subproject.

| Module | Phase | Holds |
| --- | --- | --- |
| msc-docs | MVP | The home for plans, the spec, the tool catalogue and decision records for Minecraft Server Creator. |
| msc-protocol | MVP | The shared message types and local socket transport between `msc-core` and the in-server agents, published as one versioned library. |
| msc-core | MVP | The MCP server the AI talks to. It runs servers, condenses their output, answers API questions, and drives building, world views and textures through the agents. |
| msc-agent-paper | MVP | A Paper plugin that runs inside the dev server and carries out the core's world and server commands. |
| msc-templates | MVP | Starter server projects per platform, ready for the AI to build on, with tests and conventions wired in. |
| msc-bench | MVP | Benchmark tasks and a runner that measure whether the toolset makes AI server development better on quality, speed and tokens. |
| msc-agent-fabric | Post-MVP | A server-side Fabric mod that speaks `msc-protocol`, giving Fabric servers the same world and server tools as Paper. |
| msc-agent-minestom | Post-MVP | A Minestom extension or library hook that speaks `msc-protocol`, giving Minestom servers the same world and server tools. |
| msc-agent-neoforge | Post-MVP | A server-side NeoForge mod that speaks `msc-protocol` ([ADR 0027](adr/0027-more-platforms.md)). |
| msc-agent-forge | Post-MVP | A server-side Minecraft Forge mod that speaks `msc-protocol` ([ADR 0027](adr/0027-more-platforms.md)). |
| msc-agent-vanilla | Post-MVP | Not a Gradle module: the vanilla Minecraft sources the Fabric, NeoForge and Forge agents compile in ([ADR 0027](adr/0027-more-platforms.md)). |
| msc-agent-common | Post-MVP | The platform-neutral half of every agent: operations, sliced jobs, undo and the link to msc-core. Each agent only adapts its server API to it. |
| msc-renderer | Post-MVP (library done; `world_render` tool in msc-core) | A headless renderer that turns a region into images so the AI can check how a build looks. |
| msc-textures | Post-MVP | Advanced texture and model generation beyond the MVP's palette-grid textures. |
| msc-bot | Post-MVP | A headless test player that joins the dev server as a real client, for `player_test`. |
| msc-process | Post-MVP | The server process control msc-core, msc-bench and msc-bot share: the process tree kill, which kills a command with every process it can prove descends from it and never one that only records its pid as a parent, the one RCON client, the one `server.properties` reader and writer with the server address read from it (`ServerAddress`), the one HTTP stall rule (`HttpStall`, which msc-bot uses for the pack download), the UTF-8 console flags of a server's Java (`ServerJava`), and the one atomic file writer. Its own module because the bench must not depend on core ([ADR 0004](adr/0004-bench.md), [ADR 0031](adr/0031-process-tree-kill.md), [ADR 0032](adr/0032-one-rcon-client.md), [ADR 0033](adr/0033-one-server-properties-file.md), [ADR 0034](adr/0034-one-atomic-file-writer.md)). |
| msc-plugin | Post-MVP | The Claude Code plugin: MCP config plus a launcher that runs the newest installed msc-core ([ADR 0021](adr/0021-plugin-install.md)). |

## Decisions

The Decisions table moved to [decisions.md](decisions.md) so branches that each add a row no longer conflict here ([ADR 0138](adr/0138-decisions-file.md)).
