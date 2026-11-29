# Playtest findings: what two AI-built servers taught us

Two threads each built a full game with MSC on 2026-11-12: Lumen Siege (wave defense, Paper) and Gearfall
(seven different trials and a boss, Paper). Both worked, and Gearfall was playable 20 minutes after it started.
This is the merged list of what was hard, what took needless steps and what to build next, in priority order.
Each item names its owner or says it is open. Both threads agree on the order of the first three priorities.

Lumen Siege in numbers: 148 MSC calls, 6 errors, 111 s of tool time (101 s in 7 `dev_cycle`s), about 7.7k result
tokens including images, 26 minutes wall clock. About 15 of those minutes were the EULA wait and 5 the stale
install and workspace. `server_command` was called 81 times, mostly to poll game state.

## Still open

Triaged against main on 2026-11-29; every other item below is Fixed or Dropped.

- In flight, not re-checked here: texture round 8 (magma render, proposal 46), texture round 10 (`ItemStack` dumps,
  proposal 47).
- Hollowroot 10 (rest): `goto` keeps walking after a server teleport and reports it as a fall; `tp` is sent as a
  vanilla command, which Minestom does not have.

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
10. **`player_test` details.** Open, small: `goto` keeps walking after the server teleports the player and reports a
    server teleport as a fall; `tp` is sent as a vanilla command, which Minestom does not have. Fixed (proposal 43):
    `inventory` and `hud` right after a join wait up to 20 ticks for the kit (else `inventory: none sent yet`); death
    and other translations read from the user's own client jar (`MSC_CLIENT_JAR`), else the key and its arguments;
    health reads `not sent yet` before the server sends any, and a negative one is marked as the server's.
11. **Template still open from Emberwright, confirmed:** `GameConfigTest` fails with "Should have been bound" as soon
    as the kit has a custom item; it had to become an `@EnvTest` with an `Env` parameter. Addressed by guidance: the
    Minestom template's `CLAUDE.md` has a Tests section (plain JUnit for rules, `@EnvTest` for Minestom objects).
12. **Small.** `server_logs` shows the cloud's `Picked up JAVA_TOOL_OPTIONS` line; `server_setup mode=game` is ignored
    on Minestom (said clearly); a spider brute with `MeleeAttackGoal` never closed in (Minestom pathing for wide mobs).

Not checked: how it looks in a real client, and multiplayer (beetle waves and the Warden are shared, the other trials
are per player). graphify and ponytail run only on the owner's PC and were not reachable from this cloud thread.
