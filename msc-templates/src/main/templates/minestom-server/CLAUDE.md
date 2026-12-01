# {{name}}

Minestom server for Minecraft {{minestomMcVersion}}, Java {{javaVersion}}, Gradle Kotlin DSL. Scaffolded by Minecraft Server Creator.

## Commands

- `./gradlew build`: compile and build the runnable server jar `build/libs/{{projectId}}-{{version}}.jar` (Shadow).
- `./gradlew run`: dev server in `run/` on {{serverIp}}:{{serverPort}}.

## Tests

- Keep the game's rules (scoring, round state, win and lose) in plain classes that take plain values, and test them with plain JUnit: fast, no server needed.
- Anything that makes Minestom objects (items, blocks, instances, players, events) needs the server's registries: a plain test fails with "Should have been bound". Use `net.minestom.testing`, already on the test classpath: `@EnvTest` on the class and an `Env` parameter on the test method. `Env` has `createFlatInstance()`, `createEmptyInstance()`, `createPlayer(Instance, Pos)`, `listen(Class)`, `tick()` and `destroyInstance(Instance)`.
- `dev_cycle` runs the tests on every change while the server restarts. A red test does not stop the deploy: the result shows TESTS FAILED and the new jar is running anyway, so fix it before you play.
- Minestom entity AI is minimal; after adding a hostile, verify it reaches the player with player_test or world_entities over a few seconds; if not, check its navigator/path settings for its size and terrain.

## Layout

- `src/main/java/{{packagePath}}/{{name}}Server.java`: entry point (`main`).
- `libs/msc-agent-minestom.jar`: Minecraft Server Creator's agent, started in `main`. Keep it; it stays idle unless Minecraft Server Creator started the server.
- The world starts fresh on every restart. Restore builds saved with `structure_save` at startup with `Structures.place` at the saved region's min corner, and wait for placement only after `server.start` and off the tick thread. A placed build stays only while its chunks stay loaded: tick code that touches a chunk nobody keeps loaded throws a NullPointerException saying "Unloaded chunk" (or reads air), so load the chunks you use (`instance.loadChunk`) or keep them loaded for as long as the game runs.
- `gradle/libs.versions.toml`: dependency and plugin versions.
- `libs/repo/`: msc-stdlib, an optional library already declared as a dependency. Look its API up with `api_search` (`libs/stdlib/API.md` lists it too: about 60k characters, so grep it for a type or method, never read it whole; notes starting with Platform: in it say where a method behaves differently on other platforms; `api_class` shows them too); call its Stdlib init method with the server process in main before using it.
- `.msc/`: Minecraft Server Creator's cache. If its tools are available, use them to start the server and read logs.

## From scratch

- Write every system, config, texture, model, structure and piece of text in this project yourself, for this server. Minecraft Server Creator and msc-stdlib give primitives (APIs, build steps, checks), never ready-made content: no stock themes, sounds, messages, prefab builds or textures to copy.
- `dev_cycle` reviews your source and lists findings with their fix (state kept only in memory, blocking calls on the tick thread, tasks and listeners that leak, world-changing commands without a permission check): fix them, see `msc_status guide=game`.
- The MSC agent reads the console (`server_command`, `stop`): register your commands with `MinecraftServer.getCommandManager()` and do not read `System.in` yourself, or the two readers split the lines.

## What Minestom does not do for you

Minestom runs almost no vanilla gameplay. Before a round depends on a mechanic, write it or leave it out of the game on purpose. Checked on Minestom 2026.10.07-26.2; re-check after a version bump:

- Melee: attacking fires EntityAttackEvent and nothing else. No damage, no knockback until your listener applies them.
- Fall damage, hunger and natural regeneration: none. Food only changes when you set it, and respawning refills it.
- Block drops: breaking a block (PlayerBlockBreakEvent) sets it to air and spawns no item.
- Dropping items (ItemDropEvent) spawns no item entity.
- Pickup: players pick nothing up until you call setCanPickupItem(true). Then PickupItemEvent fires and, if not cancelled, the item entity is removed, but nothing goes into the inventory: add it in your listener.
- Mobs (EntityCreature) have no AI goals and stand still. Nothing spawns naturally.
- Chunks load only near players or when your code loads them. Before you build at startup (main, createWorld), load the chunks you touch (instance.loadChunk(cx, cz), then join or chain on the futures): before that, getBlock throws Unloaded chunk, a block batch skips those chunks with only a log warning (its callback never runs), and each setBlock stops to load its chunk.
- Blocks never update on their own: no falling sand, fluid flow or redstone. Only placement rules and block handlers you register run.
- Offline mode trusts the UUID the client sends (real clients and player_test's bot send a stable one); AsyncPlayerPreLoginEvent.setGameProfile can set your own.
- Death (PlayerDeathEvent) keeps the inventory and drops nothing. Respawn goes to the respawn point, which starts at 0, 0, 0: set it, or set the position in PlayerRespawnEvent.
