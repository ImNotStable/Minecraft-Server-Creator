# ADR 0013: One-command install and first-use fixes

Status: accepted, 2026-11-12. Decided by Claude under the Operator's hand-over of build decisions. Amended 2026-11-14 (see the end).

## Context

"Usable" means: add the MSC MCP server to Claude Code with one command, start Claude Code in an empty folder, ask for a server, and get a working result with no hand-holding. Before this, a user had to build two modules, register `java -cp ...` with `MSC_WORKSPACE`, and copy the agent jar into `.msc/agent` or set `MSC_AGENT_JAR`. Running the whole flow through MCP stdio as a new user on a real Paper 26.3 server (cloud, 2026-11-12) also found friction in the tools themselves.

## Decisions

1. **`./gradlew :msc-core:installMsc` is the install.** It syncs the msc-core distribution to `~/.msc/core` (`-Pmsc.installDir` overrides) and prints one `claude mcp add msc --scope user -- "<java>" -cp "<dir>/lib/*" io.github.imnotstable.msc.core.Main` line, also saved in `claude-mcp-add.txt`. The command is the Gradle toolchain's Java by absolute path with a `lib/*` class path: no JAVA_HOME, no PATH entry, no `.bat` (which Claude Code on Windows cannot spawn without `cmd /c`). The folder is outside `build/`, so `clean` and rebuilds do not break a running Claude Code. Because `Sync` deletes extra files, the task refuses a non-empty folder that holds no earlier install.
2. **The distribution ships the agents.** `agents/` in the distribution holds the Paper agent (shadow jar) and the Fabric agent (Loom jar). The core finds its install folder from its own jar's location (`<dir>/lib/msc-core-*.jar`) and `server_setup` looks there after `MSC_AGENT_JAR` and `.msc/agent`. Release zips (`distZip`) carry the same layout. Minestom's agent stays inside the `minestom-server` template.
3. **The workspace is the folder Claude Code runs in** (unchanged default), and `project_scaffold` now treats `.mcp.json`, `.claude`, `.git`, `.idea` and `.vscode` like `.msc`: a folder holding only those counts as empty.
4. **A clean dev start reads `no errors or warnings`.** The log condenser drops Paper's root/administrator and offline-mode banners and the Windows system-report noise (any `[oshi.*]` message and `Failed to get system info for ...` with its trace). They appear on every start, the AI cannot fix them, and reporting them invited it to try.
5. **Failed tests are visible.** `dev_cycle` ran Gradle with `-q`, which hides test failures (they log at lifecycle level), so a failing test showed only "2 failed". It now runs without `-q` (with `-Dorg.gradle.welcome=never`) and the condenser drops Gradle chatter, JDK `Unsafe`/agent warnings and MockBukkit frames instead.
6. **World tools fail at once without a server.** With no server started by the core and no `MSC_CORE_ADDRESS`, an agent cannot arrive, so world and build tools answer `the server is not running` immediately instead of after a 30 second wait.
7. **Start reports where the ground is.** `server_start` and `dev_cycle` add `world <name>: top block at 0,0 is y=N (build from y=N+1)` (one heightmap read). Dev worlds are superflat with the surface at y=-61, and builds at y=64 floated in the air.
8. **A server left running by an earlier core is stopped.** *Amended by [ADR 0037](0037-server-belongs-to-its-live-core.md): the pid file also names the core that started the server, and a server whose core still runs (another session on the same workspace) is refused, not stopped.* On Windows, a core killed with its Claude Code session cannot run its shutdown hook, so Paper kept running with the world locked and the next `server_start` failed. The core now writes `.msc/server.pid` (pid and process start time) on start and deletes it on stop; `server_start`, `dev_cycle` (before deploying, since the leftover holds the old jar open) and `server_stop` stop a process that matches both and say so in one line. A reused pid never matches the start time. The leftover is asked to `stop` over RCON (settings from `server.properties`; the dev server has RCON on) so it saves the world; it is killed only if that fails or takes over 60 s, and the line then warns that changes since the last autosave may be lost. The agent does not stop the server itself when it gives up reconnecting, because an attached server (`MSC_CORE_ADDRESS`, the benchmark) outlives cores on purpose; a leftover holds memory and ports only until the next session's first lifecycle call.
9. **Follow-ups from the Fabric run and the new-user test (2026-11-12).** `project_scaffold` points at the EULA and `server_setup` before the first `dev_cycle` when a Paper or Fabric server is not set up. `dev_cycle` names the deployed jar after the built jar without its version (`lobby-0.1.0-SNAPSHOT.jar` becomes `plugins/lobby.jar`), not after the folder; it records each project's deployed jar in `.msc/deployed.properties` and deletes the earlier one when the name changes (and, once, the old folder-named jar), so the server never loads two copies. `world_heightmap` with a range over 35 prints runs (`-61*16 100*7`) and collapses repeated rows (`(x16)`): a 33 x 33 area with one platform went from about 4,400 characters to 4 lines. The Fabric agent's heightmap read `Level.getHeight`, which answers the world's bottom for a chunk that is not loaded (26.x keeps no spawn chunks loaded), so it reported y=-65 everywhere; it now loads the chunk and reads its heightmap.

## Checked

- Full build on Java 25, 55 msc-core tests.
- Cloud, real Paper 26.3 build 249 through MCP stdio from the installed distribution: scaffold into a folder with `.mcp.json` and `.claude`, `server_setup` (agent from `agents/`), `dev_cycle` with a compile error (one-line error), with failing MockBukkit tests (test names and project frames shown), then clean (`no errors or warnings`), `world_heightmap`, `build_structure`, `world_render`, `texture_generate`, `pack_build`, `build_undo`, `server_stop`.
- Cloud, Fabric 26.3 (loader 0.20.1, Fabric API 0.166.0): scaffold `fabric-mod`, `server_setup`, `dev_cycle` (build 51 s, ready 13.6 s, agent connected, no warnings), `build_fill`, `world_heightmap` (correct after the agent fix), `world_slice`, `api_search` on Fabric API, `server_command`, `server_stop`.
- Cloud: a core killed with SIGKILL left Paper running; the next core's `dev_cycle` as first call stopped it over RCON (world saved), deployed and restarted; `server_start` (`stopped a server left running by an earlier session (pid N)`) and started cleanly.
- PC (Windows 11, PowerShell, Claude Code): `installMsc`, the printed `claude mcp add` line pasted as is, `msc_status`, `project_scaffold`, `server_setup` with the bundled agent (tested by the new-user test thread).

## Consequences

- Updating is `git pull` plus `installMsc` again, with Claude Code closed on Windows (the running core locks its jars).
- With `--scope user` every folder Claude Code starts in gets a `.msc/tool-calls.jsonl` once a tool is called.

## Amendment, 2026-11-14: statements later changes made untrue (#383)

Found by reading every ADR against the code during the campaign. The original text above is kept as decided; what is true now:

- Decision 1 is superseded by [ADR 0021](0021-plugin-install.md): every `installMsc` makes a new folder `~/.msc/core/msc-core-<version>-<time>` and keeps the newest two, and MSC is registered through the `msc` plugin. The task no longer prints a `claude mcp add` line; `claude-mcp-add.txt` is written only to keep an old flat install working (ADR 0021, decision 8). So the first consequence's "with Claude Code closed on Windows" no longer applies.
- Decision 2: `agents/` holds the Paper, Fabric, NeoForge and Forge agents; Purpur runs the Paper agent and Quilt the Fabric one ([ADR 0027](0027-more-platforms.md)).
