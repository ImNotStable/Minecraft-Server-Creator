# Playtest findings: what two AI-built servers taught us

Two threads each built a full game with MSC on 2026-11-12: Lumen Siege (wave defense, Paper) and Gearfall
(seven different trials and a boss, Paper). Both worked, and Gearfall was playable 20 minutes after it started.
This is the merged list of what was hard, what took needless steps and what to build next, in priority order.
Each item names its owner or says it is open. Both threads agree on the order of the first three priorities.

Lumen Siege in numbers: 148 MSC calls, 6 errors, 111 s of tool time (101 s in 7 `dev_cycle`s), about 7.7k result
tokens including images, 26 minutes wall clock. About 15 of those minutes were the EULA wait and 5 the stale
install and workspace. `server_command` was called 81 times, mostly to poll game state.

## Still open

Earlier playtests were triaged against main on 2026-11-30.

- None from Emberfall. Not built: a bot that acts during `until` (note in game.md, Gitea PR #209, p95).
- Ashgrove (Paper, 2026-11-30), see its section: `decorate on=edge/corner` refuses a roof rim with a reason that does not say
  those modes are for indoor floors beside walls (A1); `outline` on a one-layer box fills the layer and says nothing (A2);
  `clump=` with a single block replaces every match and says nothing (A3); `trim at=base` over a hill covers the path and may
  count as roof (A4); `dev_cycle` skips saved-playtest replay when the jar is unchanged and `replay=` adds a stray `MscTester`
  (A5); a foreign process on port 25565 is not named (A6); a `dev_cycle` with an unchanged jar still reopens reached objectives,
  and the static walk check cannot know the plates open the gate (A7); the flat dev world spawns hostile mobs that kill bots (A8).

## Playtest: Ashgrove on Paper (2026-11-30)

**It ran on Paper, not Minestom.** The task text went to the tester unchanged and names no platform, so
`project_scaffold` took the default, a Paper plugin (line 22). The machine's own EULA acceptance (Jeremiah, 2026-11-12)
made `server_setup` write `eula=true`; nothing was accepted for this run. Minestom-only probes were not reachable.

Claude Code with Sonnet 5.5 ran on Flux against MSC installed from Gitea main
`84f84143b9b360810d6c4acdc38db3c17cd4db3b`, after #211, #213 and #214 merged (#212 was already in). The tester started in a
folder that held only `notes.txt` (the task text, probe p74), with the user's own plugins and hooks active. The transcript
was written beside the folder. Only `installMsc` was run on this PC. `MSC_CLIENT_JAR` was unset and no 26.x client jar
exists on this PC (the Loom cache holds only server jars), so views used MSC's approximate renderer.
Line numbers below are the transcript line of the tool result.

| Measure | Ashgrove |
|---|---|
| Start to finish | 6 min 52 s (412 s wall; the CLI reports 408.8 s over 53 turns, cost $0.74) |
| MSC calls | 41 in MSC's own log (52 tool calls in all, with 4 PowerShell, 3 Read, 2 Write, Glob, ToolSearch). Top six: 11 `build_batch`, 6 `msc_status`, 6 `player_test`, 4 `world_summary`, 3 `dev_cycle`, 3 `world_slice` |
| Errors and refusals | 1 tool error (line 58: `two objectives named gate open`), 0 permission refusals, 1 refused playtest save (118), 1 `server_start` that exited at startup (28) |
| Tool time | 247.0 s in MSC's log: `player_test` 160.6 s, `dev_cycle` 51.6 s, `server_start` 28.8 s, `build_batch` 3.1 s. Slowest: `player_test` 65.6 s, `dev_cycle` 47.4 s (first build, 108), `player_test` 40.0 s, 22.9 s |
| Result text | 54,762 chars in all 52 results. `player_test`: 4,365 / 2,559 / 2,105 / 4,805 / 2,880 / 2,064 chars (MSC log), about 3,130 average. Largest results: `msc_status guide=game` 5,911 (17), `player_test` 5,369 (230, as the CLI saw it), 4,929 (118) |
| Building and textures | 11 `build_batch` calls (2 dry runs, 9 edits e1 to e9); the first edit placed 8,208 blocks, later ones 363, 155, 414, 799, 701, 825, 702, 30. 0 `texture` calls |
| Dev cycles | 3, none red (108, 172, 224). No test files, so the line read `tests: none in src/test` |

**What worked.** From a folder holding `notes.txt` the scaffold made `ashgrove/` with the note "the workspace holds other
files: notes.txt" and no refusal (22). One `player_test` took three views, each captioned `view N (step S, at x,y,z, yaw)`
(135). Two bots opened the gate: `until title Gate open: seen at tick 1 (0.1s)` and `objectives reached: gate opens,
shrine reached` (135). The two-bot report was 3,123 chars, one block per bot, with real tick counts (216 and 148). The
steepness paint `slope=40-90` took the first time (68). `save=` refused a route that could not be walked and said where
and why (118). A replay after a rebuild found the path blocked and named the exact block (230). The final review passed
(219: "no number below the bar"). Nothing was left listening on the Ashgrove port 25570.

**Findings, worst first.** All Open. The tester's own log rated each by minutes lost.

1. **A1. `decorate on=edge`/`on=corner` used for a roof rim; the refusal does not say why.** Tool `build_batch` (76, 82). Three
   steps said `placed nothing: no edge surface in its box`. Those modes are for indoor floors beside walls, by design
   (`Detail.java:330-331` needs `floor && indoors`; `build.md:100` lists them as props for room walls and corners). The boxes
   were the plank layers themselves (y=-44, y=-43), not the air above, and a roof is outdoors. The tester switched to
   `fill ... outline` and `set` (88). Fix area: the reason text, e.g. `no indoor floor beside a wall in its box (edge and corner
   are for rooms)`. Tier rings do not count as edges.
2. **A2. `outline` on a one-layer box fills the layer; the tester wanted the ring (`walls`).** `build_batch` (88, 212). The
   fills at 87 are one block high (`fill -4,-43,-4 4,-43,4 ... outline`). `outline` is the box's shell (`Step.java:20` and
   `:47`), and in a one-layer box every cell is shell, so the whole layer is correct. The planks were also overwritten because
   y=-43 is itself a roof tier (step `fill -3,-43,-3 3,-43,3 dark_oak_planks` at 75). It showed only in `world_slice`, after
   about 5 minutes. Fix area: a note when `outline` or `hollow` is given on a box one block thick in some axis.
3. **A3. `clump=` with a single block was expected to replace a share; a mix in one step does that.** `build_batch` (181). Step 1
   had one block, so it replaced every `mossy_cobblestone_slab`, and step 2 then matched nothing (`replace= matched no block in
   its box`, as p94's note said). `clump=N` arranges a mix in patches (`BuildScript` HELP: `clump=N (patches)`); a mix such as
   `cobblestone_slab:50,stone_brick_slab:50 clump=3` does the job. Fix area: a note when `clump=` is given with a single block.
4. **A4. `trim at=base` over a hill covers the path, and the roof check goes wrong with it.** `build_batch` (165, 244),
   `world_summary` (154, 170, 183, 219). 739 slabs landed on the hill including the path steps, so the replay could not
   walk (230). `shaped roof` went from 0% to 85% in the same round, probably because the hill slabs count as roof (not
   verified). Fix area: the roof classifier (only blocks above the building footprint) and a `trim` warning when its box holds
   ground blocks.
5. **A5. `dev_cycle` does not replay a saved playtest when the jar is unchanged, and `replay=` adds a stray bot.**
   `dev_cycle` (172, 224), `player_test` (230). After a build-only edit it says "jar unchanged, server not restarted" and
   plays nothing. `replay=` also joined `MscTester` at spawn, which slimes killed with the other bots (230). Fix area: the
   replay trigger (any edit since the last replay) and the replay bot list.
6. **A6. A foreign process on port 25565 is not named.** `server_start` (28), `server_stop` (33). The start failed with
   `port 25565 already in use`, and `server_stop` said `server was not running`. The tester needed four PowerShell calls to
   find the owner (37 to 41) and changed `server-port` by hand (48). Fix area: name the owning process, or pick a free port.
7. **A7. A `dev_cycle` whose jar did not change counts as a code change.** `dev_cycle` (172, 224). Both bots reached both
   objectives at 135, after the only code change (Write at 103). `game.md:57` says every `dev_cycle` is a code change and
   reopens every reached objective. The two `dev_cycle` calls reported `jar unchanged, server not restarted` and still reopened
   both, so build edits are not the cause. The `no walkable path ... iron_bars at 0,-47,3` line is the static walk check seeing
   the gate closed; it cannot know the plates open it. That is a known limit, not a contradiction of the bots' route. Fix
   area: the objective ledger should not reopen on a `dev_cycle` with an unchanged jar.
8. **A8. Small.** The world review took four rounds (154, 170, 183, 219), each naming a fix; the dev world is flat, and its
   hint to use `world_create` was not followed (the tester says so in its final answer). Slimes in survival killed all bots
   once (230) and the tester set `difficulty peaceful` by hand (250); a dev-world test floor spawns hostile mobs by default.

**Probe results.**

| Probe | Result |
|---|---|
| p74 scaffold beside `notes.txt` | Works (22): project in `ashgrove/`, one-line note, no refusal |
| p68 roof check with candles and moss | Rough (154, 170, 219): `speckled roof 0%` with moss and candles on the roof edges, but `shaped roof` is suspect (A4) |
| p61 one `player_test`, three views | Works (135, 157): three images with `view N (step S ...)` captions. In the first run (118) all three views came from one spot because the walks failed |
| p69 `paint slope=` out of range | Not triggered: the tester sent only `slope=40-90` |
| p80 `until` after a cue already shown | Works (135): `seen at tick 1 (0.1s)` |
| p85 `save=` with misses | Works (118): refused, naming the unreachable step; the next run saved |
| p79 and p81 two-bot report | Works (135): 3,123 chars, real ticks (216 and 148, not 0) |
| p89 the already reached line | Broken (172, 224): see A7 |
| p90 test counts in `dev_cycle` | Not triggered: no tests, the line read `tests: none in src/test` |
| p94 a step placing nothing | Works (76, 165, 181): each said which step and why |
| p83 speckle pairs | Not triggered |
| p95 wait 10 guide note | Not triggered: no combat except slimes |
| p97 tool listing size | The transcript init (line 5) lists 113 tools in all; it does not report the MSC listing's size |
| p101 fittings warning names `build_undo edit=<id>` | Not triggered: no weathering |
| p100 `libs/stdlib/API.md` read whole | Not triggered: never opened; the tester read the project `CLAUDE.md` (29) |

**Not checked.** How it looks in a real client; the gate with real players (plate release, a slow second player); a Minestom
project (see top) and the Minestom-only probes; per-call timestamps (the transcript has none, so tool time comes from MSC's
log). `MSC_CLIENT_JAR` was unset (no 26.x client jar on this PC).
