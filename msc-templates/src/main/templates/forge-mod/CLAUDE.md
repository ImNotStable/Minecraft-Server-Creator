# {{name}}

Minecraft Forge server mod for Minecraft {{mcVersion}}, Java {{javaVersion}}, Gradle Kotlin DSL. Scaffolded by Minecraft Server Creator.

## Commands

- `./gradlew build`: compile; the mod jar is `build/libs/{{projectId}}-{{version}}.jar`.
- `./gradlew runServer`: dev server in `run/` with this mod loaded (ForgeGradle).

## Layout

- `src/main/java/{{packagePath}}/{{mainClass}}.java`: entry point. The mod id is `{{modId}}`.
- `src/main/resources/META-INF/mods.toml`: mod metadata; versions are filled in at build time. `pack.mcmeta` lets Forge load `assets/` and `data/`.
- `gradle/libs.versions.toml`: dependency and plugin versions.
- `libs/repo/`: msc-stdlib, an optional library already declared as a dependency. Look its API up with `api_search` (`libs/stdlib/API.md` lists it too: about 60k characters, so grep it for a type or method, never read it whole; notes starting with Platform: in it say where a method behaves differently on other platforms; `api_class` shows them too); call its Stdlib init method in the mod constructor before using it.
- `.msc/`: Minecraft Server Creator's cache. If its tools are available, use them to start the server and read logs.

## Dev server

- `run/eula.txt` must say `eula=true` before the server starts. Accepting the Minecraft EULA (https://aka.ms/MinecraftEULA) is the owner's decision: if it says `false`, ask them, never change it yourself.
- Offline mode, bound to {{serverIp}}:{{serverPort}}; RCON on port {{rconPort}}, password `rcon.password` in `run/server.properties`.
- Entities your code spawns (an NPC, armor stand, display, arena mob) need a loaded chunk, and this version has no spawn chunks: spawning at server start into an unloaded chunk does nothing and logs nothing. Spawn only in a chunk you keep loaded (`forceload add x z`, or a forced chunk from the loader's API) and spawn again on every start (the stdlib `Hologram` keeps its own chunk loaded until `remove()`).

## From scratch

- Write every system, config, texture, model, structure and piece of text in this project yourself, for this server. Minecraft Server Creator and msc-stdlib give primitives (APIs, build steps, checks), never ready-made content: no stock themes, sounds, messages, prefab builds or textures to copy.
- `dev_cycle` reviews your source and lists findings with their fix (state kept only in memory, blocking calls on the tick thread, tasks and listeners that leak, world-changing commands without a permission check): fix them, see `msc_status guide=game`.
