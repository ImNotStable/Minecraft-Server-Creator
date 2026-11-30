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
- Mossmere (Minestom, 2026-11-30), see its section: `player_test` joins port 25565 only and joined a foreign server without a
  warning when the project's server ran on 25566 (M1); the held-port advice says `set server-port` on Minestom, and a
  hand-written `server.properties` pointed the port lookup at the wrong port (M2); `bare base` stayed at 76% after the edits the review names (M3); `msc_status` refuses `plan`
  and `objectives` in one call (M4); `blend` overwrites earlier detail without saying so (M5).
- Mossmere rerun (Minestom, 2026-11-30), see its section: `dev_cycle` with an unchanged jar ignores `restart: true` and replays
  on a used server (F1); a saved `.schem` came up partly after restarts and `Structures.place` gave no sign (F2); the held-port
  advice does not name `SERVER_PORT` (F3); the land review judges a hill as a building and advises `trim at=base` over it (F4);
  the static walk check says plates are unreachable after a bot reached them (F5); `world_summary` takes one region per call (F6).

## Where the time went

| Task | How it went | Tool support today |
|---|---|---|
| Writing the plugin | Fast. 750 lines of Paper code compiled first time; `api_search` was barely needed | good |
| Build, deploy, restart | Fast. `dev_cycle` is one call and its report is short | good |
| Building the world | Slow. Both threads wrote a Python script that emits `build_fill` and `build_set` calls | weak |
| Checking the game works | Mostly impossible. Only admin commands and logs; nobody could walk, jump, aim or click | missing |
| Pointing MSC at the project | Slow, twice. The session's MSC was pinned to the wrong folder and was an old install | weak |
| Debugging game logic | Console only: each game added its own `/x status` and `/x wave N` commands and polled them | weak |
| Leaving the server up | Painful in the first test, one call (`server_detach`) in the second | fixed (#19) |

## Priority 1: let the AI verify what it built

1. **A test player.** Owner: usable-state thread (in progress). Both games shipped with "balance and jumps
   untested". The bot is only useful for games if it can: join an offline-mode server, teleport and walk to a
   position, look at and click a block or entity, use the held item, attack, and report what the player sees
   (chat, title, action bar, boss bar, inventory, health, position, resource pack accepted or not). Jump
   courses and aiming need real movement physics; if that is out of reach, say so in the tool so the AI
   reports it as untested.
2. **See game state, not only blocks.** Done (ADR 0018). `world_summary` counts entities but nothing lists them. Add a
   `world_entities` tool: type, name, tags, health and position for a region. Wave spawns, NPCs and holograms
   could then be checked without a player.
3. **Wait instead of poll.** Done (ADR 0018). `server_wait until=<regex> timeout=<s>` returns when a log or chat line
   matches. It replaces the poll loops behind most of Lumen Siege's 81 `server_command` calls.
4. **Dev server defaults that fit games.** Done (ADR 0018). The dev server is creative and peaceful, so a combat game
   silently does nothing until the plugin overrides it. Add `server_setup mode=game` (survival, normal
   difficulty) and say the mode in the `server_start` report. Also document that chunks without a player do
   not tick: spawners far from spawn need chunk tickets (both games hit this).
5. **Fast-forward.** Done, docs only (ADR 0018). `server_command "tick sprint 600"` already speeds up timers and waves.
   Put it in the server instructions and the project `CLAUDE.md` so AIs use it when testing.

## Priority 2: remove the build scripts

6. **Hollow box and walls.** Owner: usable-state thread (in progress). Every room was four fills.
7. **A batch build call.** Fixed (#26, `build_batch`, ADR 0015). One call that takes a list of fills, sets and structures, applies them as one
   edit and returns one undo id. Both scripts existed mainly to send 50 to 400 small calls; a batch removes
   the script, the bridge traffic and the per-call tool overhead.
8. **More shapes.** Fixed (#26: cylinder, ring, disc, sphere, dome, line with a width, block mixes). Cylinder or ring (hollow, radius, height), disc, sphere or dome, and
   a line from A to B with a width. Every shape and fill should accept a weighted block pattern such as
   `grass_block:78,moss_block:10`, which is what makes terrain look natural.
9. **Stamp, repeat and rotate.** Fixed (#26: stamps with `rotate`; `repeat` on every step since R4). Place one structure at several points, rotated (for example four rifts
   facing the centre) or repeated with an offset (a jump course, pillars, lamp rows).
10. **Terrain by radius bands.** Fixed (#26, `terrain` step): floor, then beach, then water.
11. **Check block names before building.** Fixed (#26: legend name checks and `dryRun`). 3 of Lumen Siege's 11 generated structures failed on a
   renamed block. A dry-run flag, or validation of the whole legend before the first block is placed, turns
   three failed calls into one message.
12. **Render gaps.** Fixed (#20 colours; #39 draws entities as numbered markers and hologram and sign text). Entities and text
   displays are not drawn, so an NPC or hologram cannot be checked in `world_render`. Draw them as markers.

## Priority 3: starting and pointing MSC

13. **Stale installs.** Owner: usable-state thread (in progress). The build stamp (#18) made it visible; a
   warning when the install is older than the newest release would make it unmissable.
14. **Switch workspace without restarting.** Fixed (#24, `msc_workspace`). The workspace is the folder Claude Code started in. Both
   threads worked around it with a private stdio-to-HTTP bridge. A `msc_workspace` tool (or a `workspace`
   argument on `project_scaffold` that the core then adopts) removes the workaround.
15. **A stale tool list hides new options.** Follows from the stale-install item. The second thread missed `project_scaffold`'s
    `package` option because the session's old install did not list it.

## Priority 4: fewer steps in every game

16. **A game template.** Done: `project_scaffold template=paper-game`. Both plugins rewrote the same base: join kit, adventure mode, keep inventory,
    respawn point, no natural spawns, fixed time and weather, admin commands to jump to any stage, progress
    saved to config. A `paper-game` template with those and a stage/zone skeleton saves about 150 lines and
    gives every game the test hooks the bot will need. At the least, document the admin debug-command pattern.
17. **Resource pack after a restart.** Fixed (#20 inside a session; #24 writes the pack to `server.properties`, `PackProperties.java`). Was: on
    `server_detach`, also write the pack URL and hash to `server.properties`, so a restart outside MSC keeps it.
    That needs a fixed or configurable `pack_build` port instead of a random one.
18. **Item models.** Fixed (#24: `texture ... model=handheld`). `texture_create model=handheld`, so swords and tools are held correctly
    without a separate `model_create` call.
19. **`server_command` output.** Fixed (#24: broadcasts during the command are returned, `ServerConsole.java:219`). Commands that reply with a broadcast return nothing, and
    non-ASCII replies broke a Windows console client. Capture broadcasts made during the command.
20. **EULA step.** Fixed (#24: `server_setup` gives the exact question and says Minestom needs no EULA, `EulaPrompts.java:21`). Both threads lost minutes waiting for the owner's answer to arrive in a
    form their permission checks accepted. `server_setup` should print the exact sentence to ask the owner, and
    the docs should say Minestom has no EULA step, for cases where the owner is away.

## Already fixed by the playtests

Wrong `item_model` id in the wiki (#16), `texture_recolor` wording (#16), build stamp in `msc_status` (#16, #18),
block name suggestions (#17), `server_detach`, ground level that ignores builds, command syntax errors and the
scaffold `package` option (#19), pack sent again after a restart and render colours (#20).

## What worked and should not change

`dev_cycle` as one call, `api_search` and `api_class` for names that moved in 26.x, condensed logs ("no errors or warnings"), the ground-level line, text structures for
irregular builds such as the maze, `world_render` for a quick look, textures drawn from text, and
`server_detach`.

## Third playtest: Tidewright on Minestom (2026-11-12)

A tide puzzle game (five different trials and a boss) built on Minestom with current main (3bc7a82), using
`msc_workspace`, `build_batch`, `server_setup mode=game`, `server_wait` and `player_test`.

| | Lumen Siege (Paper) | Gearfall (Paper) | Tidewright (Minestom) |
|---|---|---|---|
| Start to playable | 26 min (15 of them EULA wait) | about 20 min | 19 min |
| MSC calls | 148 | not counted | 76 |
| `server_command` calls | 81 (polling) | many | 4 |
| Build calls | 14 `build_structure` from a 230-line script | dozens of fills from a script | 3 `build_batch` (35k blocks) |
| Game code | 900 lines, compiled first time | 750 lines | 1,000 lines, one compile error |

**What the new tools removed.** `build_batch` replaced the build scripts: the whole archipelago (6 islands, piers,
sandbar, lighthouse, reef, a flooded tank, palms stamped six times) was one call, with a dry run that checked every
block name first. A short generator was still needed for the lighthouse spiral (no helix shape) and for repeated
posts. `msc_workspace` replaced the bridge's pinned folder and stopped Gearfall over RCON with a world save. No
EULA wait on Minestom. The game's own test environment replaced polling: no `server_wait` was needed.

**Friction, worst first.**
1. **`player_test` cannot join Minestom.** The test player speaks 26.3 and Minestom is 26.2, so it is kicked at login,
   yet the tool said "joined as MscTester (survival, op)" first. Fixed in the PR with this doc: the tool now says the
   versions differ before trying, and a kick at login is an error. Then #30 made it join 26.2 servers: it pings the server and loads MCProtocolLib 26.2 in its own class loader (ADR 0016). Accepting any protocol on the server does not help
   (the configuration packets differ). The trials were verified instead with Minestom's `@EnvTest` players, ticking
   the real server: lighthouse flood, four raid waves, breath, boss shield. That worked well and is worth
   recommending for Minestom.
2. **Minestom worlds were not saved.** The template kept the world in memory, so every `dev_cycle` would have
   erased what `build_batch` built. Fixed: the template now uses an `AnvilLoader` in `run/world` and saves on stop.
3. **`project_scaffold` refused the workspace** after `msc_workspace` or `server_setup` had created `.msc`. Fixed: `.msc`
   no longer counts as content.
4. **The bridge is still needed** for a fresh install: the session's own MSC is pinned to the old install, so
   `msc_workspace` cannot help until Claude Code restarts. Fixed by the `msc` plugin (ADR 0021): it starts the
   newest install, so `/mcp` reconnect picks up a fresh install and no bridge is needed.
5. **`msc_status` says "server: stopped"** for a server detached by an earlier core, while `server_stop` finds and
   stops it. Fixed (#53: it says "running, left by an earlier session", `MetaTools.java:225`).
6. **`api_class` hides inherited interface constants**: `MinecraftServer.PROTOCOL_VERSION`, `Attribute.SCALE` and
   `DimensionType.OVERWORLD` all come from interfaces and were missing. Fixed (R4): `api_class` lists inherited constants.
7. **No spiral or helix shape** in `build_batch`, and no `repeat` for single `set` steps. Fixed (R4): `helix` step, and `repeat=N step=DX,DY,DZ` on every step.
8. **Shadow warnings in `dev_cycle` failures** (ten lines of DuplicatesStrategy notes). Fixed in the template.
9. **The tool log stays in the start folder** after `msc_workspace`. Fixed (#181: the log moves with the workspace, `Core.java:537`).

## Fourth playtest (texture round): Emberwright on Minestom (2026-11-12)

A small forge game scaffolded from `minestom-game` on main `3be087a`, driven through an installed core over MCP stdio
in the cloud. Goal: use every texture tool on a real pack, then shrink them ([ADR 0023](adr/0023-texture-tools.md)).

**What it made.** Ember shard (`gem`, then pulsing), ember ingot (`ingot`), ember ore (`ore` pattern, 8 colors), a
frost shard recolored from the ember shard, a forge hammer and smoked fish drawn as text (no tool or food shape
existed), a scrolling 16-frame retexture of vanilla `minecraft:block/magma`, and a `cube_all` model. The kit gives
six items with `item_model` and `item_name` set. `pack_check`: 0 problems. `player_test` saw the pack offered and
downloaded with a matching SHA-1. 32 calls, 4,645 result tokens in total; the texture calls were under 100 ms each.

**Findings, worst first.**
1. **Too many tools for one act.** Draw, generate and recolor end in the same write; animate always followed one of
   them. Fixed by ADR 0023: one `texture` tool, `pack` for build and check (8 tools to 4).
2. **No tool or food shapes.** The hammer and fish took 16 hand-written rows each. Fixed: `sword`, `pickaxe` and
   `food` shapes with a coloured handle or bone.
3. **`texture_view` printed every frame of an animation** (2,255 characters for 8 frames). Fixed: frame 1 and
   `frame 1 of N`.
4. **`pack_build` printed only the check summary**, so an error needed `pack_check` as well. Fixed: a build lists
   the first 5 problems.
5. **Re-animating failed** with "scroll needs a square texture" because the file was already a strip. Fixed: it
   starts from frame 1.
6. **`texture_generate` for a block already writes a `cube_all` model**, which the result did not make clear, so
   `model_create` was called for nothing. Fixed (proposal 49): a `model=block` result names the block model
   (`block model <ns>:block/x (cube_all)`) beside the `item_model`, and for a non-`minecraft` namespace says that placed
   blocks show it only where a blockstate points at it (`pack_asset blockstates/...`).
7. **Template: items with components break plain unit tests.** `GameConfig.game()` building an `ItemStack` with
   `DataComponents.ITEM_MODEL` throws "Should have been bound" outside Minestom's test environment, so
   `GameConfigTest` had to become an `@EnvTest`. Dropped (the game templates are gone: bare templates, ADR 0073, b2c557a3). Was: give `Kit` a `custom(material, model,
   name)` helper and make `GameConfigTest` an `@EnvTest` from the start.
8. **`world_render` drew vanilla colours for retextured magma.** The pack overrides `minecraft:block/magma`, the
   client's name for the magma block texture; the renderer looked up `block/magma_block`. Fixed: blockstate and
   model from the pack and the client jar (MSC_CLIENT_JAR), else name rules incl. `<x>_block` -> `<x>` (proposal 46).
9. **`dev_cycle` said "no agent connected"** once on a fast restart although the agent connected a moment later
   (the next `pack` call reached it). Fixed (#53: the start waits a little for an expected agent, `ServerManager.java:387`).
10. **The `dev_cycle` failure output printed whole `ItemStack` dumps** (3,239 characters for two failed asserts).
    Fixed (proposal 47): a failed object assert shows both values from their first difference and says where, and
    any other line over 300 characters is cut in the middle, so every failed test's name stays in the budget.

Not checked: how the pack looks in a real client (needs the owner's client).

## Release-gate playtest: Hollowroot on Minestom (2026-11-12, roadmap R10)

An original six-trial game built from `minestom-game` on main `ac9dc73`, driven through an installed core over MCP stdio
in the cloud: the heartseed of a giant hollow tree went dark. Trials: wake four sporecaps in a root maze, climb a
four-turn spiral inside the trunk, survive three bark-beetle waves (a spider brute in the last), ring three
growing bell echoes back in order, a 120-second jump run across the canopy, and the Blight Warden, a ravager shielded
by three blight roots that regrow at half health. Custom items (Thorn Blade, Sap Bread that heals, Heartseed), an
animated retextured shroomlight and a recoloured blight stem. The test player finished all six trials and the game.

| | Tidewright | Hollowroot |
|---|---|---|
| Start to finished playtest | 19 min (to playable) | 25 min (thread start to the bot finishing the game) |
| MSC calls | 76 | 120: 31 `player_test`, 28 `api_search`, 17 `server_command`, 11 `dev_cycle`, 8 `world_summary`, 6 `build_batch`, 5 `texture` |
| Errors | not counted | 3 (a wrong `path` end point, a missing argument, a package-private class) |
| Tool time | not counted | 633 s, 512 of them in `player_test` (it plays in real time) |
| Result text | not counted | 80k chars, 49k from `player_test` |
| Game code | 1,000 lines | about 700 new lines plus 450 lines of tests |

**What worked.** The world was one `build_batch` (17,719 blocks, dry run first) and five small fixes. `helix` made the
trunk staircase in one line. `world_summary path` caught two unwalkable branches and the blocked top of the spiral
before the bot tried them. `dev_cycle` took 10 s per edit with tests (1 s jar, 2.5 s restart, tests in parallel) and
1.6 s unchanged. The new `player_test` steps carried the whole playtest: `inventory` showed the custom item models,
`hud` the boss bar, action bar, titles and pack, `use x,y,z` the block clicks, `attack <type>` the fights, `slot` and
`use` the healing bread. It found five game bugs no unit test had: the beetles killed the player in three seconds,
the Warden spawn-camped the respawn point, the spiral's top was capped by its own platform, a heartseed was given
three times, and progress was lost on every reconnect.

**Findings, worst first.**
1. **`minestom-game` loses progress on every reconnect.** Without Mojang auth Minestom gives a random UUID at each
   login, and `Progress` saves by UUID. Fixed in the PR with this section: the template sets vanilla's offline UUID
   from the name at pre-login.
2. **Resource pack sources are not committed.** Every template's `.gitignore` ignores `.msc/`, which holds the pack
   sources the `texture` tool writes, so a game's custom textures are lost on a fresh clone. Fixed: `.msc/*` with
   `!.msc/pack/`.
3. **Retexturing a vanilla texture replaced vanilla's models.** `texture name=minecraft:block/crimson_stem` also wrote
   a `cube_all` block model and an item definition over vanilla's `cube_column` stem. Fixed: `minecraft:` textures
   get no model unless `model=` asks for one.
4. **`use x,y,z` clicked blocks 30 blocks away, through walls.** Minestom accepts it, so a trial "passed" that a
   player could not. Fixed: the result says when the block is beyond a player's reach. The game now checks reach too.
5. **A failed `server_command` hid the exception.** The last 30 console lines were all framework frames, without the
   `NullPointerException: Unloaded chunk` line. Fixed: the console lines are trimmed like `server_logs` (Minestom
   frames now count as framework).
6. **`installMsc` made a launcher that is not executable** on Linux (`copyRecursively` drops file modes). Fixed.
7. **`path` routes cannot be followed as written.** Routes merge straight runs and do not mark jumps, so `goto` on
   block centres walked off a branch twice. Fixed: `player_test` `walk x,y,z` plans the same route and follows it
   step by step, jumping each gap and step up, and says where it falls off or gets stuck.
8. **`api_class` misses constants from package-private interfaces.** `Attribute.MAX_HEALTH` lives in the
   package-private `Attributes`, so neither `api_class Attribute` nor `api_class Attributes` shows it. Fixed (c75c07f3, ADR 0065: members of a package-private supertype show on its public subtype; not re-run live).
9. **`build_batch line ... w=2` is one block wide on a diagonal.** Fixed (f9c87169, #304: the line sweeps a round brush, 2x2x2 at w=2); fills were used instead.
10. **`player_test` details.** Fixed: `goto` stops on teleport (`Script.Goto.endsOnTeleport`, `TestPlayer.position` 'moved by server to', #65/#186); `tp` is supported on Minestom (`msc-agent-minestom` `DevTeleport` registers a dev `/tp`, #212). Fixed (proposal 43):
    `inventory` and `hud` right after a join wait up to 20 ticks for the kit (else `inventory: none sent yet`); death
    and other translations read from the user's own client jar (`MSC_CLIENT_JAR`), else the key and its arguments;
    health reads `not sent yet` before the server sends any, and a negative one is marked as the server's.
11. **Template still open from Emberwright, confirmed:** `GameConfigTest` fails with "Should have been bound" as soon
    as the kit has a custom item; it had to become an `@EnvTest` with an `Env` parameter. Addressed by guidance: the
    Minestom template's `CLAUDE.md` has a Tests section (plain JUnit for rules, `@EnvTest` for Minestom objects).
12. **Small.** Fixed: `server_logs` drops `Picked up (JAVA_TOOL_OPTIONS|_JAVA_OPTIONS|JDK_JAVA_OPTIONS)` banners in `LogCondenser.EXPECTED`. `server_setup mode=game` is ignored
    on Minestom (said clearly). Addressed by guidance: a spider brute with `MeleeAttackGoal` never closed in (Minestom template `CLAUDE.md` documents AI/pathing verification and navigator settings for wide mobs).

Not checked: how it looks in a real client, and multiplayer (beetle waves and the Warden are shared, the other trials
are per player). graphify and ponytail run only on the owner's PC and were not reachable from this cloud thread.

## Build playtest: Lanternfall on Minestom (2026-11-29)

A solo build playtest on Flux using Claude Code with Sonnet 5.5 and the MSC plugin installed from main `e0871012`.
The playtester started in a fresh workspace with the build brief and used the scaffolded project's files and MSC tools.
`MSC_CLIENT_JAR` was unset (no). The headless views use MSC's approximate renderer.

Lanternfall is a roughly 60×60 hill above a lake, with three lantern posts up the path to a ruined shrine. The bot
joined, received the Lantern Key, walked the route, lit all three posts, saw the completion title, and reached the
hidden room at y=-41 after the final restart. The game loop passed. The shrine's final review still had three findings.

| | Hollowroot | Lanternfall |
|---|---|---|
| Start to finished playtest | 25 min | 13 min 59 s to Claude exit, 13 min 31 s to the bot reaching the room |
| MSC calls | 120 | 108. Top six were 22 `build_batch`, 19 `player_test`, 13 `world_render`, 9 `world_slice`, 8 `world_heightmap`, 7 `dev_cycle`. |
| Errors and refusals | 3 errors | 5 tool errors, including the scaffold, setup and start rejections. No permission refusals. Two additional failed dev cycles and four `walk` steps that reported no route for the requested feet block. |
| Tool time | 633 s, 512 s in `player_test` | 382.1 s summed call-to-result time (378.0 s in MSC's log). Slowest were `dev_cycle` at 181.9 s and 33.0 s, then `player_test` at 28.1 s and 25.7 s. `player_test` took 117.6 s in all. |
| Result text | 80k chars, 49k from `player_test` | 71,761 chars, 19,381 from `player_test`. Largest were the game guide (5,740), build guide page 2 (4,730), build guide page 1 (3,916), and first shrine review (2,418). Image references count as text. The 31 images themselves do not. |
| Building and textures | 6 `build_batch` calls, 5 `texture` calls | 22 batches (20 edits, one dry run, one rejected), 93,147 reported placements and 77,624 changes across edits, including overwrites and air. Three `texture` calls and two `pack` calls. |
| Dev cycles | 11 | 7 total. One red compile showed the exact checked exception and source line. One red startup timed out with an empty log. No assertion went red. |

**What worked.** Heightmaps, slices and renders helped the playtester reshape the hillside and align the path and posts.
The first spawn view looked straight into dirt. The playtester moved spawn, cut a landing and added a guide lantern.
The final spawn view showed the path and guide lantern, while the hill hid the shrine until partway up. The altar
view showed the completion title and amber-veined bricks. The bot got to the room at `4.57,-41.00,-11.51` with
20.0 health. The pack's final version passed lint and texture review, and the bot downloaded all 1,600 bytes with
a matching hash. The shrine review improved from six findings to three (speckled roof 34%, bare base 64% and two
floating blocks). The tester did not run a whole-land review. The session detached successfully and the run supervisor
then stopped the server and pack host.

**Findings, worst first.** Evidence numbers refer to lines in the playtest transcript.

1. **Fixed (proposal 60). Build previews miss damage to gameplay blocks.** `build_batch` dry-ran the shrine with aggregate counts
   (line 174), yet a later `world_slice` showed the candle at y=-36 instead of its authored y=-34
   (lines 178–179, 489). The tester traced the shifted altar to `weather break=`. A wide batch with three `smooth`
   passes also crossed the lantern posts, which had to be rebuilt (lines 407–408, 436–437). The broken altar
   delayed entry until it was rebuilt (lines 530–531, 562). Fix area: show removals and moved blocks in dry runs
   per step, and document how to exclude gameplay blocks when weathering or smoothing a built area.
   Known gaps: `decorate` is not covered; steps nested in `repeat` or `group` are not reported.
2. **Fixed (p59). Saved map edits can leave the running Minestom world stale.** After `structure_save` saved a revised map,
   `dev_cycle` kept the running world because the jar was unchanged (lines 539–548). The tester had to stop and start
   manually. The stop still said 26 blocks were gone and asked for another save even though the saved bounds covered
   those edits (lines 551–554). Fix area: detect changes to external schematics on a dev cycle and use saved bounds to
   distinguish protected edits from unsaved ones before shutdown. Fixed: `dev_cycle` restarts on an unchanged jar when
   a `.schem` under the workspace was written since the server started ("restarted: structures changed (...)"), and a
   `structure_save` counts the earlier edits wholly inside its region as saved, so the stop no longer lists them.
3. **Fixed (p56, #165; `ServerRun` hint, p63). Schematic-load guidance leads to a silent Minestom startup stall.**
   The generated standard library index omitted `IOException` from `Structures.place` (line 50), which cost a
   compile retry (line 311). Waiting for `Structures.place(...).join()` before `server.start` then returned “server
   not ready after 180s” with no logs (lines 324, 331). Moving the load after start recovered. The next cycle spent
   another 30.1 s stopping the stuck process (lines 335–339). Fixed: `Structures.place` declares `IOException`, and
   its javadoc and the Minestom `CLAUDE.md` say to wait for placement only after `server.start`, off the tick thread;
   a start that times out with only a JVM option banner in the console says the main method may be blocked before
   `server.start`.
4. **Fixed. The Minestom playtest timeline always reported zero server ticks.** Every `player_test` result said
   `0 server ticks`, including a 26.8 s route with the title at 21.8 s (line 608). The wall-clock timeline was usable.
   On Omen, Minestom 26.2 sent no newer world-age sample during 3.7 s calls on either a bare scaffold or a game
   with the day clock paused. The paused-clock game's world age still rose from 20 to 120. Calls over two seconds
   now report that ticks are unknown when the received world age stays the same.
5. **Fixed. A batched playthrough returned only its last view.** The final run asked for four views and returned
   only the hidden-room image. The playtester made separate spawn and halfway calls (lines 607–608, 613–616).
   Each call now returns up to four images with step captions and blocks sampled at the view step
   ([ADR 0152](adr/0152-player-test-view.md)).
6. **Fixed (proposal 57). World-region argument names vary between tools.** `world_heightmap region=...` was rejected and worked
   on retry with `area=...` (lines 67–71). `world_render`, `world_slice` and `world_summary` use `region`.
   Fixed (proposal 57): `world_heightmap` takes `region` instead of `area`, and accepts both 2D and 3D corners (ignoring y). `area` is removed.

**Probe results.**

| Probe | Result | Evidence |
|---|---|---|
| #142 / #145 / #147 | Works for join, rejoin and dev teleport. UUID unverified. | `fresh` rejoined MscTester and received the kit and pack (line 347). `tp -4.5,-44,8.5` moved the bot and printed the confirmation (line 393). The trace did not record both UUIDs. |
| #151 / p44 | Unexercised. | No `[unloaded-chunk]` finding or `review-ok` marker appeared. The startup stall happened while waiting on chunk loading and did not exercise the source check for a block read in an unloaded chunk. |
| #149 / #153 | Rough. | The views showed a post at spawn, the shrine partway up and the white sidebar text with its red score at the right (lines 557, 615–616). Views prompted spawn and landing changes. `world_render` showed the numbered bot marker (line 569). No other entity entered a first-person view, and batched views only returned the last image. |
| #154 / p45 | Works. | The first `LanternRulesTest` used three plain JUnit tests and no Minestom objects (line 305). The playtester reported all three passed. No game test needed `@EnvTest`. |
| #155 / p43 | Rough coverage. | Inventory showed the Lantern Key and its model after an explicit 40-tick wait on join (line 347). Health read 20.0 throughout. Inventory without the wait and death text were unexercised. |
| p46 | Works. | The shrine `world_render` showed the custom amber-veined texture on `cracked_stone_bricks` after the pack was served (line 569). |
| p47 | Unexercised. | The compile error was concise (line 311). No test assertion failed, so the condensed assertion output did not run. |
| p49 | Unexercised. | The key used `model=item` and the vanilla block was retextured without `model=block`. |
| Result-text cost | Works. | `player_test` averaged 1,020 chars per call (19,381 across 19), about 35% below Hollowroot's approximately 1,581 (49k across 31). |

**Not checked.** A real Minecraft client, multiplayer, the full land review, and `world_tour`. The first scaffold
rejection came from the mandated transcript file already being in the workspace; scaffolding into a subfolder worked.
The playtester used built-in file and shell tools in the generated project. The trace shows no reads of the MSC
repository, architecture decision records or prior playtest findings.

## Playtest: Emberfall Arena on Minestom (2026-11-29)

Claude Code with Sonnet 5.5 ran on Flux against MSC installed from Gitea main
`581c9d33daa8716f228f038725addb87c7ede101`, after #184 and #186–#189 merged.
The playtest began at 22:36 Central time (04:36 UTC on November 30) in an empty folder.
Claude received the game brief and used the MSC plugin and file tools scoped to the workspace.
The transcript was written beside the workspace. `MSC_CLIENT_JAR` was initially unset and was set
for this run to a verified Minecraft 26.2 client jar. Minestom ran without accepting the EULA.

| Measure | Hollowroot | Lanternfall | Emberfall |
|---|---|---|---|
| Start to finish | 25 min | 13 min 59 s | 13 min 22 s to exit, 12 min 55 s to both bots seeing victory on the final build (line 535) |
| MSC calls | 120 | 108 | 96. Top six were 17 `player_test`, 13 `msc_status`, 12 `build_batch`, 9 `api_search`, 9 `api_class`, and 8 `dev_cycle`. |
| Errors and refusals | 3 errors | 5 tool errors, 2 red cycles, 0 permission refusals | 4 tool errors (lines 14, 44, 115, 492), 1 red cycle, and 0 permission refusals. Combat actions could miss inside a successful tool response. |
| Tool time | 633 s, 512 s in `player_test` | 382.1 s summed call to result, 117.6 s in `player_test` | 360.4 s summed call to result (359.6 s in MSC's log), 311.4 s in `player_test`. The four slowest were all `player_test`: 91.8 s (513–517), 54.2 s (435–438), 27.4 s (448–449), and 24.9 s (532–533). The slowest other call was the first `dev_cycle` at 19.7 s (53–54). |
| Result text | 80k chars, 49k from `player_test` | 71,761 chars, 19,381 from `player_test` | 124,886 chars, 63,436 from `player_test` (3,732 per call on average, range 825–5,986). The five largest results were combat calls: 5,986 (438), 5,985 (449), 5,982 (517), 5,962 (533), and 5,958 chars (409). Text counts include image references. |
| Building and textures | 6 batches, 5 texture calls | 22 batches, 93,147 placements, 3 texture calls | 12 batches (7 edits, 4 previews, 1 rejection), with 46,487 placements and 22,336 changes, including overwrites and air. One 4,056-block edit was undone. Two `texture` calls and two `pack` calls. |
| Dev cycles | 11 | 7, 2 red | 8, 1 red. The compile failure named four missing `Player.getMaxHealth()` calls with file and line (293). The clean test reports gave time (508). Test XML confirmed 11 passed across two classes. |

**What worked.** The tester shaped a crater, built a weathered ring and four braziers, drew an ember item and an
animated brazier face, and saved the 73×15×73 arena (lines 90–136, 170–194). The startup loaded it without a stall,
and a later external schematic save triggered a restart (305–306, 505–508). Ann and Bob saw the wave and kills
sidebar, took damage from foes and respawned at the gate (322–328, 395–402). On the final build they reached
victory together across several calls. The pack loaded with a matching hash and clean lint, all six objectives were
current, and the tester detached the server and pack host (517, 525, 530–545). The server was listening on
`127.0.0.1:25565` after Claude exited. The final arena review still flagged speckled ground at 17%.

**Findings, worst first.** Evidence numbers refer to lines in the transcript.

1. **Fixed in #194 (p85). Routine combat misses prevent saving a replay.** `player_test save=full_playthrough` refused to save
   because step 3 found no zombie within reach (lines 513–517). A mob can be out of reach during an ordinary
   fight. The bots later finished the same round and all objectives were recorded (525, 530–540). No replay
   file was produced. Fix area is the script and replay result model. Let authors mark best-effort combat actions
   and require explicit checks for passing the run. Follow-up: proposal p85.
2. **Fixed in #195 (p79). Long two-bot results cut off the evidence needed to judge the fight.** Five `player_test` responses
   hit the cap after repeating each bot's pose and time between actions (lines 409, 438, 449, 517, 533).
   The 91.8-second call cut 241 lines. The tester used short HUD and status calls to recover state (525, 530).
   The final winning call also listed earlier milestones as unmet for that call, even though `msc_status` showed
   every objective current (535, 540). Fix area is the multi-bot report. Preserve terminal state and objectives
   before trimming, condense repeated intermediate poses, and label call-local and recorded objective results. Bot sections also run together with no line break:
   `first chat 0.0 s[Bob]` and `in this callobjectives reached:` (517, 535). `PlayerTools.play` (about line 666)
   appends `[name]` right after a report that does not end with a newline. Follow-up: proposal p79.
3. **Fixed in #191 (p82) and #207 (p94). A terrain paint preview missed damage to the built ring.** `build_batch` previewed the slope paint and
   lighting with aggregate placements (lines 142–143). The edit painted built surfaces, and the post-edit slice
   no longer showed the campfire at `-8,-59,-8` (149–155). Undo restored it, and a narrower detail pass kept it
   (160–165). The cause is that paint is not checked for fittings: the dry run already prints `would touch detail
   blocks`, but `DetailHits.reshapes()` covers only weather, smooth and erode, so a paint step never reports them.
   Fix area is `paint` scope and preview. Show what the edit will replace or cover, including affected
   blocks in a planned build, and expose a way to restrict the paint to specified terrain blocks. Follow-up: proposal p82.
4. **Fixed in #192 (p83). The ground speckle review gave too little detail to fix the last failure.**
   `world_summary review=true` moved from 30% to 17% after the tester simplified the ground (lines 469, 477–483).
   The next edit left the same figure, and two nearly identical review regions appeared as separate failures
   (498–501, 508). The tester could not tell which block types drove the score, and the fix line gives stock examples (`snow on
   stone, magma in blackstone`), not this ground's blocks. It also says `at the place it gives` without giving a
   place. Fix area is the review output and ledger. Show the material pairs and sample positions behind the score, and identify overlapping review records. Follow-up: proposal p83.
5. **Fixed in #194 (p80). `until title` misses a cue heard earlier in the same call.** `until title` matches only titles heard
   since that bot's previous step (`Script.java` about line 445, `heardSincePreviousStep`). At 517, `Wave 1 cleared`
   arrived during Ann's earlier attack steps, so the later `until title Wave 1 cleared` waited for a title she had
   already been shown, and Ann died standing. At 438, `until title Wave 2` matched at tick 1 because the Wave 2
   title came during the previous step, the one where she died; it was not a broad match. The bot could already act;
   it was waiting for a cue that had passed. The tester alternated short waits with named attacks and continued
   across calls (532–535). Fix area is `until`: also match a cue heard earlier in the call, and document match
   scope and attack pacing. Follow-up: proposal p80.
6. **Fixed in #196 (p84). Combined status updates return a generic rejection.** `msc_status` refused a call containing both
   `plan` and `objectives` with a list of accepted modes (lines 43–44). The tester saved the plan and objectives
   in separate calls (51–52, 310–311). Fix area is mode validation and tool help. Name the conflicting fields and
   say to send one mode per call. Follow-up: proposal p84.
7. **Fixed in #195 (p81). Short bot segments report `0 server ticks in this call`, which is false.** Every short segment says
   so (lines 517, 535), but 0.3 s is about 6 ticks. `TestPlayer.timeLine` trusts packet ticks when they did not
   move and less than 2 s passed. Minestom sends no time packets, so that reads as a known 0, and the server's own
   count (p75) is ignored. This is a defect in the p58/p75 work, not roughness. Fix area is `timeLine`: use the
   server's count when packets give none. Follow-up: proposal p81.
8. **Fixed in #200 (p90). A green cycle gives test duration without a test count.** `dev_cycle` showed `tests 0.9s` after the
   schematic restart (line 508), with `jar 0.9s` after only a schematic change. That suggests Gradle's test task
   was up to date, so no tests ran that cycle; the counts would have to say `up to date`. The generated Gradle test
   reports confirmed 11 passes. Fix area is the `dev_cycle` summary. Report passed, skipped, failed and up-to-date
   counts when the build provides them. Fixed by PR #200 (proposal 90): green dev_cycle now says how many tests ran, or that Gradle skipped them.

**Probe results.**

| Probe | Result | Evidence |
|---|---|---|
| p62 objectives | Works for declaration and tracking. | The combined call was refused (43–44). The tester saved a gate region, two wave-clear titles, the victory title, sidebar text, and a lit-campfire block check before the first bot call (310–311, 322). All six were current at the end (540). The undeclared nudge never appeared. |
| p55 sidebar checks | Seen check works. | The game guide explained seen checks on Minestom (15). The tester used `seen sidebar "Your Kills"` from the first successful declaration and reached it (310–311, 323). The score-check advice and the switch from score to seen were unexercised. |
| p54 replay | Broken for this combat script. | `save=full_playthrough` refused at the first out-of-reach attack, step 3 (513–517). No saved playthrough or later replay. |
| p59 schematic restart | Works. | A later edit and `structure_save` were followed by `restarted: structures changed (run/emberfall_arena.schem)` (498–508). The run detached, so a separate `server_stop` after a save was unexercised. |
| p60 weather / replace | Partial coverage. | Four campfires were placed before `weather`; the weather call used `swap=` and `break=` (110–112, 121–128). Neither weather result named the campfires, and a follow-up summary still counted four (136). No `replace=` on this weather pass. The later `paint` exposed a related preview gap (142–165). |
| p61 views | Unexercised. | No `player_test view` actions or step captions. The two separate `world_render` calls returned one image each (129, 485). |
| p58 / p75 ticks | Works on measured waits, defective on short segments (finding 7). | 150 ticks from the server over 7.5 s (323) and 147 over 7.4 s (438). Short bot segments displayed `0 server ticks in this call` alongside wall time (354, 517, 535), though 0.3 s is about 6 ticks. |
| p57 / p72 / p70 land | Works. | `world_heightmap region=` returned a heightmap (95–96). The startup reported shaped tops y=-61 to -53 and the top at 0,0 (305–306). The terrain batch reported its top heights, peak and centre (90–91). |
| p56 startup placement | Works. | The tester inspected `Structures.place` (172–173). The generated setup started the server before waiting for placement, gated player entry on that future, and showed a ready server with the saved terrain (305–306). No startup stall. |
| p53 mob approach | Works in play. | The tester queried mob AI (174–175), watched entities and waited at the gate (322–328), then confirmed reachable hits, mob damage and respawns (395–402). It fixed a game-side re-aim bug after knockback (388–396, 542). |
| p65 walk snapping | Unexercised. | The bots fought from the gate. No `walk` action or snap note. |
| p67 / p77 texture speckle | Clean examples only. | The two drawn 16×16 textures passed the pack review (186–194). No speckle finding or isolated diagonal-run case appeared. |
| p68 roof with plants / candles | Partial coverage. | The ring already had plants (469). After adding candles, shaped roof changed from 35% to 33% and speckled roof stayed 0% (477–483). The batch also changed other blocks, so it did not isolate the candle filter. |
| p69 slope error | Unexercised. | Valid slope ranges ran (90–91, 142–149). No rejected slope range. |
| p73 mode / tick sprint | Rough discovery. | The tester tried `mode=game`; `server_setup` named the Minestom reason and the retry succeeded (12–17). The guide labels tick sprint unavailable on Minestom (19), and the tester never called it. |
| p74 foreign files at scaffold | Unexercised. | The empty-workspace scaffold succeeded on the first attempt (20–21). No foreign files were present. |
| p76 open review repeats | Partial coverage. | An unchanged review was condensed in repeated cycles (306, 391). Changed findings were printed in full (348, 429, 464, 508). Slightly different regions left two overlapping open entries (508). |
| p78 render path | Works. | Both `world_render` calls reported a workspace-relative `.msc/renders/render-…png` path (129, 485). |
| Two bots | Works for play; rough reporting. | The first result contained both names and one round-start chat announcement (323). Both bots appeared in combat reports and saw victory (396–402, 535). Death and respawn appeared at the gate, but the death message showed literal `%1$s` and `%2$s` (328, 517). That is a game-side message: the server sends the death translation without its arguments, `Text.java` shows the template unchanged as a real client does, so the client jar does not matter, and the bot reports it faithfully. The tester added named death chat in game code (341–342). |

**Not checked.** A real Minecraft client, a failing test assertion, a dedicated stop after saving, and the
unexercised cases above. Tester file accesses recorded in the transcript stayed inside the generated Emberfall project.

## Playtest: Ashgrove on Paper (2026-11-30)

**It ran on Paper, not Minestom.** The task text went to the tester unchanged and names no platform, so
`project_scaffold` took the default, a Paper plugin (line 22). The machine's own EULA acceptance (the Operator, 2026-11-12)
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

## Playtest: Mossmere on Minestom (2026-11-30)

**The run was blocked at the playthrough.** `project_scaffold` took `template=minestom-server`; Minestom needs no EULA and none
was accepted. A `java.exe` left over from an earlier Emberfall run (PID 40676, started 22:46 the night before) held port 25565
on Flux, so the tester moved its own server to 25566. `player_test` has no port parameter and joined 25565, the Emberfall
server, without a word. Every walk failed against Emberfall's world, one bot was killed by its mobs, the save was refused and
no objective was reachable. The three views show Emberfall. The build, the reviews and the dev loop were exercised; the
gate puzzle, the saved route and every replay probe were not. The held port was real and was not staged. The process was not
stopped (it is not MSC's to kill), so a rerun needs it stopped first.

Claude Code with Sonnet 5.5 ran on Flux against MSC installed from Gitea main
`884844ef9e9b310333e329fdd94d495b3050302c`, which holds #227 (and #228, #229). The tester started in a folder that held only
`notes.txt` (the task text, probe p74), with the user's own plugins and hooks active, and `--dangerously-skip-permissions`.
The transcript was written beside the folder. Only `installMsc` was run on this PC. Line numbers below are the transcript
line of the tool result.

| Measure | Mossmere |
|---|---|
| Start to finish | 4 min 27 s (267 s wall; the CLI reports 262.4 s over 58 turns, cost $0.88) |
| MSC calls | 42 in MSC's own log (57 tool calls in all, with 12 Bash, 2 ToolSearch, 1 Write). Top six: 11 `build_batch`, 8 `msc_status`, 5 `dev_cycle`, 5 `world_summary`, 3 `world_heightmap`, 3 `world_render` |
| Errors and refusals | 1 tool error (35: `plan and objectives go in separate calls`), 0 permission refusals, 1 refused playtest save (267), 2 `dev_cycle` that exited at startup on the held port (38, 62) |
| Tool time | 48.9 s in MSC's log: `dev_cycle` 24.3 s, `player_test` 19.8 s, `build_batch` 3.9 s. Slowest: `player_test` 19.8 s, `dev_cycle` 11.7 s (first build, 38), 3.4 s, 3.3 s |
| Result text | 57,187 chars in all 57 results. `player_test`: one call, 4,730 chars (MSC log; 3 images, 591 image tokens). Largest results: `Bash` 6,629 (21) and 5,859 (18), `msc_status guide=game` 5,911 (22), `player_test` 4,730 (267) |
| Building and textures | 11 `build_batch` calls (1 dry run, 10 edits e1 to e10, e2 undone with `build_undo`); the first edit placed 23,172 blocks (terrain), later ones changed 5,046, 4,253, 4,199, 263, 26, 163, 58, 57 and 28. 0 `texture` calls |
| Dev cycles | 5, 2 red on the held port (38, 62), 3 green builds (70, 245, 254) with `tests: none in src/test`; 245 and 254 ended on `1 review still failing` |

**What worked.** From a folder holding `notes.txt` the scaffold made `mossmere/` with the note "the workspace holds other
files: notes.txt" and no refusal (16). `server_stop` and the first `dev_cycle` named the process on the port (PID 40676, java.exe,
started 22:46, "not an MSC server") instead of saying only "already in use" (38, 48). A `decorate on=edge` that placed nothing
now says why: `no indoor floor beside a wall in its box (edge and corner are for rooms; a roof rim is a fill walls or set)`, with
the step number (181). The world review separated roof from base: `speckled roof 0%` with moss and candles on the roof edges and
`shaped roof` rising 0%, 63%, 72% as the tester added stairs (198, 206, 230). A second review with no real change said
`SAME FINDINGS ... no number better. Do what the fix names` (230). `dev_cycle` on a Minestom stop said the build is gone and
named `structure_save` and `Structures.place` with the min corner (245); the tester saved and placed the region. A repeat
`dev_cycle` said `unchanged since your last dev_cycle` (254). The `player_test` damage run was one line, `health 20.0 -> 0.0
in 10 hits over 9.0 s` (267).

**Findings, worst first.** All Open.

1. **M1. `player_test` joins port 25565 only, and joins a foreign server without a warning.** Tool `player_test` (267), after
   `dev_cycle` (70) had started the project's server on 25566 ("agent connected"). The bots joined Emberfall; the only signs
   were its title, sidebar and chat, and a spawn (3,-59,24) that differed from the objectives. All eight actions failed with
   `no route: nobody can stand at 0,-60,-12` (Emberfall's coordinates), the save was refused, and the tester lost the
   playthrough, the three views and the objectives (about 4 minutes, the whole point of the task). Fix area: `player_test`
   joins the port the started server actually listens on (the agent link knows it), and refuses or warns when the server it
   reached is not the one `dev_cycle` started.
2. **M2. The held-port advice is wrong for Minestom.** `dev_cycle` (38, 62), `server_stop` (48). On Minestom the PortOwner
   fix says `set server-port`, which Minestom never reads (`PortOwner.java` has one tail for every platform). `gamePort`
   also reads `server.properties` on Minestom, so the tester's hand-written file (59) pointed the lookup at 25566, where
   nothing was held, and the older fallback printed (62). The tester found `SERVER_PORT` in the main class by itself (67).
   About 6 minutes and 3 `dev_cycle` calls. Fix area: one fix line per platform; for Minestom, name the `SERVER_PORT` variable or the `server.start(...)` line,
   and say that `player_test` must follow (M1).
3. **M3. `bare base` stuck at 76% after the edit the review names.** `world_summary` (206, 215, 223, 230), `build_batch` (204,
   213, 221, 228). Three rounds, including `trim ... at=base` and `decorate on=ground`, left it at 76% (the line named is the
   plateau rim at y -41, x -4..9, z -14..0). The last call was `SAME FINDINGS` and the work was left not done (245, 254). About
   8 minutes. Fix area: the bare-base classifier (which faces count when the base is a stepped plateau) and a fix line that
   names the cells that still fail, not only the line.
4. **M4. `msc_status` takes one of `plan`, `objectives`, ... per call.** `msc_status` (35). The tester sent plan and
   objectives together; the refusal is clear and cost about 30 s. Small. Fix area: accept both, or say it in the tool
   description.
5. **M5. `blend` before paving wiped a plateau laid just before; the step does not say it overwrites.** `build_batch`, from
   the tester's log only (not found again in the transcript). About 3 minutes, redone. Small. Fix area: one line in the step's
   help.

**Probe results.**

| Probe | Result |
|---|---|
| p74 scaffold beside `notes.txt` | Works (16): project in `mossmere/`, one-line note, no refusal |
| p68 roof check with candles and moss | Works (198, 206, 230): `speckled roof 0%`, `shaped roof` follows the stairs added |
| p61 one `player_test`, three views | Rough (267): three images with `view N (step S, at x,y,z, yaw)` captions, but all three from one spot because every walk failed, and of Emberfall (M1) |
| p69 `paint slope=` out of range | Not triggered: the tester sent `slope=48-90`, `32-48`, `30-90` (112, 118) |
| p80 `until` after a cue already shown | Not triggered: `until title Gate open` ended `stopped: died` (267) |
| p85 `save=` with misses | Works (267): `playtest not saved: step 1 ... no route`, naming the step and why |
| p79 and p81 two-bot report | Partly (267): one block per bot, real ticks (338 and 4, not 0), 4,730 chars; on the wrong server |
| p89 the already reached line | Not triggered: no objective reached |
| p90 test counts in `dev_cycle` | Not triggered: no tests, `tests: none in src/test` (38, 70) |
| p94 a step placing nothing | Works (181): names the step and the reason |
| p83 speckle pairs | Not triggered |
| p95 wait 13 guide note | Not triggered: no combat on this project's server |
| p97 tool listing size | The transcript init (line 5) lists 113 tools in all; it does not report the MSC listing's size |
| p101 fittings warning names `build_undo edit=<id>` | Not triggered: no weathering |
| p100 `libs/stdlib/API.md` read whole | No: `grep` and one `sed -n 878,900p` (98, 100) |
| p110 second `dev_cycle` after the objectives are reached | Not triggered: no objective was reached |
| p111 build edit then `dev_cycle` replays | Not triggered: no saved route (the save was refused); 254 only shows `unchanged since your last dev_cycle` for reviews |
| p112 dry-run notes with step lines | Not triggered: the one dry run (174) had no `decorate`, `outline` or `clump=`; the real run shows the note with its step (181) |
| p113 `trim at=base` soil note | Not triggered: the box (203) stood on a stone-brick plateau, not a grass hill; no note, as expected |
| p114 held port | Triggered by a real process, not staged: PID, name and start time named (38, 48); advice wrong for Minestom (M2) |
| p116 damage fold | Works (267): `health 20.0 -> 0.0 in 10 hits over 9.0 s` is one line; the death key has no killer argument on Minestom, so there was nothing to shorten |
| p118 and A8 | Not triggered (Minestom spawns no mobs of its own; the mobs that killed Ann were Emberfall's) |
| p120 unnamed `wait` joins no `MscTester` | Not triggered: every line in the script named its bot |
| A1 `decorate on=edge` refusal | Works now (181): the reason says edge and corner are for rooms |
| A2 `outline` on a one-layer box | Not triggered: no `outline` step |
| A3 `clump=` with a single block | Not triggered |
| A4 `trim at=base` over a hill | Not triggered (see p113) |
| A5 saved route replay on an unchanged jar | Not triggered: no saved route |
| A6 foreign process on 25565 | Works in part: named (38, 48), advice wrong (M2) |
| A7 unchanged jar reopens objectives | Not triggered: no objective reached |

**Not checked.** The gate puzzle with two bots, the saved playthrough and every replay probe (p110, p111, p120, A5, A7), the
three views of the shrine, p89, p90 with tests, and how it looks in a real client. A rerun needs port 25565 free (PID 40676
stopped by its owner) or M1 fixed. Per-call timestamps are in MSC's log only. `MSC_CLIENT_JAR` was unset and no 26.x client
jar exists on this PC, so views used MSC's approximate renderer.

## Playtest: Mossmere rerun on Minestom (2026-11-30)

**The run played end to end.** Two bots climbed the path, stood on both plates, the gate opened, the title `Gate open` showed,
and the route saved and replayed. This is the run the first Mossmere run could not make (it joined a foreign server on 25565).
A leftover `java.exe` (PID 40676) still held 25565 on Flux, so the tester moved its own server to 25575 by editing
`SERVER_PORT` in the main class; `player_test` joined the announced port (#233) and every walk ran on the project's own world.
The held port was real and not staged; the process was not touched.

Claude Code with Sonnet 5.5 ran on Flux against MSC installed from Gitea main `a2ab64e2ca3e9e529fd74ece501339887486c4ad`
(holds #232, #233, #236). The tester started in a folder that held only `notes.txt` (the task text, probe p74), with the user's
own plugins and hooks active, and `--dangerously-skip-permissions`. The transcript was written beside the folder. Only
`installMsc` was run on this PC. Line numbers below are transcript lines of the tool result; durations and sizes are from MSC's
`.msc/tool-calls.jsonl`.

| Measure | Mossmere rerun |
|---|---|
| Start to finish | 9 min 41 s (the CLI reports 580.8 s over 76 turns, cost $1.08) |
| MSC calls | 54 in MSC's log (74 tool calls in all: 15 `Bash`, 2 `PowerShell`, 2 `ToolSearch`, 1 `Read`, 1 `Write`). Top six: 11 `dev_cycle`, 8 `build_batch`, 7 `msc_status`, 6 `world_heightmap`, 5 `server_stop`, 4 `world_summary` |
| Errors and refusals | 1 tool error (243: `name and why go with one region`), 0 permission refusals, 1 refused playtest save (328), 2 failed replays (231, 275) |
| Tool time | 313.2 s in MSC's log: `dev_cycle` 207.5 s, `player_test` 97.7 s, `server_start` 3.4 s, `build_batch` 2.1 s. Slowest: `dev_cycle` 75.7 s (231, a replay that waited 1200 ticks), 69.3 s (275, a replay), `player_test` 66.8 s (328, a failed save), `dev_cycle` 18.3 s and 18.0 s (replays that passed) |
| Result text | 50,639 chars in MSC's 54 results (the transcript's `Bash` results add more). Largest: `msc_status guide=game` 5,911 (24), `player_test` 4,010 (328; 4,571 in the transcript), `msc_status guide=build` 3,979 (28), `player_test` 2,806 and 2,805 (220, 377), `world_summary` 2,306 (317); `Bash` 10,777 (27) |
| Building and textures | 8 `build_batch` calls (e1 to e8): 6,307, 1,241, 270, 1,107, 474, 238, 65 and 8 blocks placed (e1 is the terrain); 0 `texture` calls |
| Dev cycles | 11; red: 53 (held port), 361 and 368 (the tester's own compile errors), 231 and 275 (replay failed). None ran tests (`tests: none in src/test`) |
| Playtests | 3 `player_test` calls: 220 (all objectives reached, saved), 328 (save refused, see F2), 377 (reached, saved) |

**What worked.** The gate puzzle played with two bots: `[moved by server]` noted, the title and subtitle printed, `objectives
reached: Ann stands on plate A, Bob stands on plate B, gate opens, title shown` (220, 377). One `player_test` gave three images
with `view N (step S, at x,y,z, yaw)` captions and a marker line for the other bot (220). `until title Gate open` after the title
had already shown said `already shown at step 13 (tick 270)` instead of waiting (220, 377). The saved route replayed through
`dev_cycle` (`playtest mossmere-gate: ok (15 steps, 14.9s)`, 240, 310), and a replay ran after a build edit with the jar
unchanged (231). A `decorate` that placed nothing named its step and reason (172); `outline` on a one-high box said `outline on
a box 1 block high is the whole layer; walls gives the ring` with each step number (165). The shrine review split roof from base:
`speckled roof 0%` with moss carpet and candles on the roof edges, `shaped roof` 0% then 68% after the stair eaves (245, 264),
and ended `no number below the bar` (264). `paint ... slope=30-50` and `slope=50-90` painted the hill by steepness (151). The first
`dev_cycle` showed the BindException with a cause line and the main-class line (53). `player_test` bots joined the project's
server on 25575 (#233).

**Findings, worst first.** All Open.

1. **F1. `dev_cycle` with an unchanged jar runs the replay on the live, already-played server, and `restart: true` is ignored.**
   `dev_cycle` (231). After build edits only, the jar was unchanged, so `dev_cycle ... restart: true` said `jar unchanged:
   server.jar kept, server not restarted (server_stop then server_start restarts it)` and replayed on a world where the gate had
   latched open. The replay failed `step 14 "Ann: until title Gate open": not seen in 1200 ticks` after 75.7 s. The tester needed
   `server_stop`, then another `dev_cycle` (240). About 2 minutes. Fix area: `restart: true` restarts whatever the jar, and a
   replay always starts from a fresh server (or says the server holds state from an earlier run).
2. **F2. A saved `.schem` placed through `Structures.place` came up partly after two restarts; the cause is not found.**
   `dev_cycle` (275, 310), `player_test` (328), `server_logs` (336), `world_heightmap` (298 max y -42, 334 max y -52 on the same
   code). Twice after a restart only the far chunk row of the saved hill existed, so a walk failed with `no route: nobody can
   stand at 2,-54,4 (air)`, the save was refused, and the tester's tick task threw `NullPointerException: Unloaded chunk at
   0,-51,7` (206, 336). The tester worked around it with a preload-and-retry in its own code (308) and did not find the cause; it
   may be its own sequencing. About 10 minutes, the largest cost of the run. Fix area: `Structures.place`'s future completes only
   when the chunks are placed (or the guide says to preload and wait), and the guide names the `Unloaded chunk` error.
3. **F3. The held-port advice does not name `SERVER_PORT`.** `dev_cycle` (53). The text says `change the port in the main class's
   server.start(...)`; the template reads the port from `SERVER_PORT` (line 32 of the main class), and the tester spent about 4
   minutes in `PowerShell` and `Bash` (56 to 74) to find it. p124 asked for the variable by name. The holder's PID and name came
   from the tester's own `PowerShell` (56); `dev_cycle` named only the cause. Fix area: on Minestom the fix line names the
   `SERVER_PORT` environment variable and the line that reads it, and the holder.
4. **F4. The land review judges a hill as a building and advises `trim at=base` across the whole hill.** `world_summary`
   `review=true` on `-16,-61,-3 16,-42,40` (317): flat roofs, plain wall tops 86%, bare base 97%, and `trim -13,-60,-2 16,-48,39
   ... at=base` over the whole hill and path. Applying it would cover the path (the A4 failure). The tester left the review
   failing (about 3 minutes). Fix area: a region that is mostly land gets the land checks only, and no `trim at=base` is advised
   over it.
5. **F5. The static walk check says the plates are unreachable after a bot reached them.** `dev_cycle` (275, 361, 372): `Ann
   stands on plate A: reached ...; no walkable path from spawn: not reachable from 2,-60,-8 to 0,-52,7 ... 8 blocks straight up`.
   The saved route and `player_test` had walked there (220, 377). A7's first half works now (`reached before the last code change
   (2026-11-30)` after a real code change); the second half (the static check cannot know the path) is still broken. Under a
   minute, but it reads as a failure. Fix area: skip or soften the static check for an objective a bot reached.
6. **F6. `world_summary` refuses two regions in one call.** `world_summary` (243). `name and why go with one region; review
   named builds one by one` is clear; about 20 s. Small. Fix area: accept a list or say it in the tool description.

**Probe results.**

| Probe | Result |
|---|---|
| p74 scaffold beside `notes.txt` | Works (20): project in `mossmere/`, no refusal |
| p68 roof check with candles and moss | Works (245, 264): `speckled roof 0%`, `shaped roof` 0% then 68% |
| p61 one `player_test`, three views | Works (220, 377): three images, `view N (step S, at x,y,z, yaw)` captions, the other bot marked |
| p69 `paint slope=` out of range | Not triggered: `slope=30-50` and `50-90` (151) |
| p80 `until` after a cue already shown | Works (220, 377): `already shown at step 13 (tick 270)` |
| p85 `save=` with misses | Works (328): `playtest not saved: step 7 ... no route: nobody can stand at 2,-54,4 (air)` with the step and a hint |
| p79 and p81 two-bot report | Works (220): one block per bot, real ticks (130 and 125, not 0), 2,806 to 4,010 chars |
| p89 the already reached line | Works (275, 372): `reached before the last code change (2026-11-30)` after a code change |
| p90 test counts in `dev_cycle` | Not triggered: `tests: none in src/test` |
| p94 a step placing nothing | Works (172): `step 21 decorate placed nothing: no top surface in its box (on=top needs the air above ...)` |
| p83 speckle pairs | Works (317): `mostly coarse_dirt in gravel (49, e.g. -13,-61,3)` names the pair and a cell |
| p95 wait 13 guide note | Not triggered: no combat |
| p97 tool listing size | Not reported: the transcript init (line 5) lists 113 tools in all, no size for the MSC listing |
| p101 fittings warning with `build_undo edit=<id>` | Not triggered: no weathering |
| p100 `libs/stdlib/API.md` read whole | No: `grep` and `sed -n 875,900p` only (35, 46) |
| p110 second `dev_cycle` after objectives, no code change | Not triggered: the only repeats (361 to 368) followed a failed build; 240 and 310 showed no objective block after a pass |
| p111 build edit then `dev_cycle` replays; a second says `no code or world change since the last replay` | First half works (231: replay after a build edit, jar unchanged); second half not triggered (no repeat with no change) |
| p112 dry-run notes with step lines | Not triggered: no dry run was sent; the real runs show notes with step numbers (165, 172) |
| p113 `trim at=base` soil note | Not triggered: no `trim` step |
| p114 held port | Triggered by a real process, not staged: cause shown (53); advice incomplete (F3) |
| p116 damage fold | Not triggered: no damage |
| p118 and A8 | Not triggered (Minestom spawns no mobs) |
| p120 unnamed last `wait` joins no `MscTester` | Not triggered: every line in the saved route names its bot (the file ends `Ann: hud`) |
| p123 bots join the announced port | Works (220, 377): server on 25575, bots there |
| p124 Minestom held-port line names `SERVER_PORT` | Broken (53): names `server.start(...)`, not the variable (F3) |
| p126 plan and objectives in one call | Not triggered: sent apart (37, 204) |
| M3 floating pieces after `trim at=base` on a plateau | Not triggered: no `trim` step, so no box to save |
| A1 `decorate on=edge` refusal | Not triggered: no `on=edge` step (the `on=top` note, 172, is clear) |
| A2 `outline` on a one-layer box | Works now (165): the note says `walls gives the ring` |
| A3 `clump=` with a single block | Not triggered |
| A4 `trim at=base` over a hill | Open: advised over the whole hill by the land review (F4); not applied |
| A5 saved route replay on an unchanged jar | Works for the replay (231) but on a used server (F1); the stray `MscTester` was not seen (all lines named) |
| A6 foreign process on 25565 | Works in part (53): the cause is named; PID and name came from the tester's `PowerShell` (56) |
| A7 unchanged jar reopens objectives | First half works (275, 372); the static walk check still contradicts a bot that reached them (F5) |

**Not checked.** p110 and the second `dev_cycle` line of p111 (no clean repeat without a change), p112 dry runs, p113, M3 and A3
(the tester never ran `trim`, `clump=` or a dry run), p116, p120, p126, how it looks in a real client, and the root cause of F2.
Per-call timestamps are in MSC's log only. `MSC_CLIENT_JAR` was unset and no 26.x client jar exists on this PC, so views used
MSC's approximate renderer.
