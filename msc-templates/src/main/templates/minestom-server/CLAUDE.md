# {{name}}

Minestom server for Minecraft {{minestomMcVersion}}, Java {{javaVersion}}, Gradle Kotlin DSL. Scaffolded by Minecraft Server Creator.

## Commands

- `./gradlew build`: compile and build the runnable server jar `build/libs/{{projectId}}-{{version}}.jar` (Shadow).
- `./gradlew run`: dev server in `run/` on {{serverIp}}:{{serverPort}}.

## Layout

- `src/main/java/{{packagePath}}/{{name}}Server.java`: entry point (`main`).
- `libs/msc-agent-minestom.jar`: Minecraft Server Creator's agent, started in `main`. Keep it; it stays idle unless Minecraft Server Creator started the server.
- The world is generated in memory and not saved: it starts fresh on every restart. Save builds with `structure_save` and place them in main with msc-stdlib's Structures.place at the min corner of the saved region.
- `gradle/libs.versions.toml`: dependency and plugin versions.
- `libs/repo/`: msc-stdlib, an optional library already declared as a dependency. Look its API up with `api_search` (`libs/stdlib/API.md` lists it too); call its Stdlib init method with the server process in main before using it.
- `.msc/`: Minecraft Server Creator's cache. If its tools are available, use them to start the server and read logs.

## From scratch

- Write every system, config, texture, model, structure and piece of text in this project yourself, for this server. Minecraft Server Creator and msc-stdlib give primitives (APIs, build steps, checks), never ready-made content: no stock themes, sounds, messages, prefab builds or textures to copy.
- `dev_cycle` reviews your source and lists findings with their fix (state kept only in memory, blocking calls on the tick thread, tasks and listeners that leak, world-changing commands without a permission check): fix them, see `msc_status guide=game`.
