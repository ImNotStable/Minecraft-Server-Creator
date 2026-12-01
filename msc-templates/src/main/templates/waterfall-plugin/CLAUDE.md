# {{name}}

Waterfall (BungeeCord) proxy plugin, Java {{javaVersion}}, Gradle Kotlin DSL. Scaffolded by Minecraft Server Creator.

## Commands

- `./gradlew build`: compile; the plugin jar is `build/libs/{{projectId}}-{{version}}.jar`.
- `./gradlew runWaterfall`: dev proxy in `run/` with this plugin loaded (run-waterfall). Waterfall has no EULA step.

## Layout

- `src/main/java/{{packagePath}}/{{mainClass}}.java`: entry point, a `Plugin`.
- `src/main/resources/bungee.yml`: the plugin metadata; `main` names the entry point.
- `gradle/libs.versions.toml`: dependency and plugin versions.
- `libs/repo/`: msc-stdlib, an optional library already declared as a dependency. Look its API up with `api_search` (`libs/stdlib/API.md` lists it too: about 60k characters, so grep it for a type or method, never read it whole; notes starting with Platform: in it say where a method behaves differently on other platforms; `api_class` shows them too); call its Stdlib init method with the plugin in `onEnable` before using it.
- `.msc/`: Minecraft Server Creator's cache. If its tools are available, use them to start the server and read logs.

## From scratch

- Write every system, config, texture, model, structure and piece of text in this project yourself, for this server. Minecraft Server Creator and msc-stdlib give primitives (APIs, build steps, checks), never ready-made content: no stock themes, sounds, messages, prefab builds or textures to copy.
- `dev_cycle` reviews your source and lists findings with their fix (state kept only in memory, tasks and listeners that leak, world-changing commands without a permission check): fix them, see `msc_status guide=game`.
