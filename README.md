# Minecraft Server Creator

A toolset that helps an AI develop custom Minecraft servers on any platform. This is one git repo (a monorepo); each folder is a module. It targets the latest stable Minecraft release on Paper, Purpur, Folia, Fabric, Quilt, NeoForge, Forge and Minestom, and the Velocity proxy ([Platforms](docs/wiki/Platforms.md)).

The AI creates everything from scratch: every build, interior, landscape, texture, model, config and line of code. MSC gives it only general primitives, guidance and quality reviews, never prefabs, presets, templates of content or stock assets ([ADR 0106](msc-docs/docs/adr/0106-from-scratch.md)).

## Quick start (Claude Code)

1. Install msc-core (needs nothing but this repo; Gradle fetches Java 25 if missing):

   ```
   ./gradlew :msc-core:installMsc        # Windows: gradlew.bat :msc-core:installMsc
   ```

   Each run puts msc-core and its Paper, Fabric, NeoForge and Forge agents in a new folder under `~/.msc/core`.
2. Add the `msc` plugin to Claude Code once (it needs `java` on PATH, any version from 17):

   ```
   /plugin marketplace add <this repo's folder>      (or: /plugin marketplace add ImNotStable/Minecraft-Server-Creator)
   /plugin install msc@msc
   ```

   The plugin's launcher starts the newest install every time, so you never re-register MSC after an update. Coming from an older install? Remove the old registration first: `claude mcp remove msc -s user`.
3. Make an empty folder, start `claude` in it and ask for a server, for example: "Make a Paper lobby plugin with a /spawn command and build a small spawn platform." The AI scaffolds the project there (`project_scaffold`), downloads Paper and installs the agent (`server_setup`), then builds, deploys and restarts in one call (`dev_cycle`).

### Codex, Gemini CLI and other MCP clients

Install msc-core as in step 1, then register the plugin's launcher as an MCP server named `msc` (it needs `java` 17+ on PATH and picks the newest install, like the plugin). Use the full path to your checkout:

- Codex, in `~/.codex/config.toml`:

  ```toml
  [mcp_servers.msc]
  command = "java"
  args = ["/path/to/Minecraft-Server-Creator/msc-plugin/launcher/io/github/imnotstable/msc/plugin/MscLauncher.java"]
  ```

- Gemini CLI, in `~/.gemini/settings.json` (or `.gemini/settings.json` in the project folder):

  ```json
  { "mcpServers": { "msc": { "command": "java", "args": ["/path/to/Minecraft-Server-Creator/msc-plugin/launcher/io/github/imnotstable/msc/plugin/MscLauncher.java"] } } }
  ```

Start the client in an empty folder, as in step 3. MSC's guidance reaches every client through the MCP server's instructions and `guide`, so no `AGENTS.md` or `GEMINI.md` is needed ([ADR 0068](msc-docs/docs/adr/0068-quality-bar-for-any-agent.md)). After `installMsc`, restart the client to pick up the new install.

The resource pack is served on `127.0.0.1` by default, so only a game on the same machine downloads it. For friends on your network, set `MSC_PACK_HOST` to your machine's LAN address in the MCP server's environment.

Every dev server except Minestom and the Velocity proxy (Paper, Purpur, Folia, Fabric, Quilt, NeoForge, Forge) needs your agreement to the Minecraft EULA (https://aka.ms/MinecraftEULA). Nothing accepts it by default. To turn on automatic acceptance for your machine, install with `./gradlew :msc-core:installMsc -Pmsc.acceptEula=true`, or say yes once when the AI asks (it passes `acceptEula=true`). Either one confirms that you read and accept Mojang's EULA, as set out in [TERMS.md](TERMS.md), and from then on MSC writes `eula=true` for every such dev server on that machine ([ADR 0020](msc-docs/docs/adr/0020-machine-eula.md)).

Step-by-step guide: [Wiki](https://github.com/ImNotStable/Minecraft-Server-Creator/wiki) (source in `docs/wiki/`).

To update after pulling new code, run `installMsc` again, then reconnect msc in `/mcp` (or restart Claude Code). Claude Code can stay open: each install is a new folder. Tool reference: [msc-docs/docs/tools.md](msc-docs/docs/tools.md).

| Module | What it is |
| --- | --- |
| [msc-docs](msc-docs/README.md) | Plan, tool catalogue, protocol and decision records |
| [msc-protocol](msc-protocol/README.md) | Messages and transport between the core and the agents |
| [msc-core](msc-core/README.md) | The MCP server the AI talks to |
| [msc-agent-common](msc-agent-common/README.md) | The platform-neutral half of every agent |
| [msc-agent-paper](msc-agent-paper/README.md) | Agent for Paper and Purpur |
| [msc-agent-fabric](msc-agent-fabric/README.md) | Agent for Fabric and Quilt |
| [msc-agent-neoforge](msc-agent-neoforge/README.md) | Agent for NeoForge |
| [msc-agent-forge](msc-agent-forge/README.md) | Agent for Forge |
| [msc-agent-vanilla](msc-agent-vanilla/README.md) | Vanilla Minecraft sources the Fabric, NeoForge and Forge agents compile in (not a Gradle module) |
| [msc-agent-minestom](msc-agent-minestom/README.md) | Agent for Minestom |
| [msc-templates](msc-templates/README.md) | Starter projects per platform |
| [msc-renderer](msc-renderer/README.md) | Headless renderer behind `world_render` |
| [msc-textures](msc-textures/README.md) | Texture and resource pack generation |
| [msc-bot](msc-bot/) | Headless test player behind `player_test` |
| [msc-bench](msc-bench/README.md) | Benchmark tasks and runner |
| [msc-process](msc-process/README.md) | Server process control shared by msc-core, msc-bench and msc-bot: the process tree kill, the RCON client, the `server.properties` reader and writer (`ServerPropertiesFile`), the server address read from it (`ServerAddress`), the HTTP stall rule (`HttpStall`), the UTF-8 console flags of a server's Java (`ServerJava`) and the atomic file writer (`AtomicFile`) |
| [msc-plugin](msc-plugin/README.md) | The Claude Code plugin and its launcher |

## Build (developing this repo)

Java 25 and Gradle 9.9 (wrapper). Gradle downloads Java 25 if it is not installed.

```
./gradlew build
```

Working conventions for humans and AI are in [CLAUDE.md](CLAUDE.md).

The full plan is in [msc-docs/docs/plan.md](msc-docs/docs/plan.md). To report a bug or propose a change, see [CONTRIBUTING.md](CONTRIBUTING.md); security problems go through [SECURITY.md](SECURITY.md).

## License

Apache License 2.0: see [LICENSE](LICENSE) and [NOTICE](NOTICE). The third-party libraries MSC ships, the ones scaffolded projects bundle and their licenses are listed in [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) ([ADR 0115](msc-docs/docs/adr/0115-license.md)). The code MSC scaffolds and the code the AI writes in your project are yours.

MSC is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft. It ships no Mojang code or assets; the Minecraft servers it runs are downloaded from their official sources and run under the [Minecraft EULA](https://aka.ms/MinecraftEULA) ([TERMS.md](TERMS.md)).
