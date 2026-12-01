
## Corpus Check
- 80 files · ~39,188 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1434 nodes · 3215 edges · 73 communities (25 shown, 48 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 185 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Vec3
- org.bukkit.event.EventHandler
- MongoRepository
- Database
- Json.java
- Datapack
- Hologram
- Cache
- DatabaseType
- Economy
- Redis
- ItemBuilder
- Format
- net.kyori.adventure.text.Component
- Gui
- Query
- list
- .plugin
- Store
- Repository
- Definition
- CommandTree
- Codec
- Override
- LootTable
- Dialogue
- Structures.java
- Game
- Permissions
- Messages
- Listener
- Text.java
- Row
- Prompt
- Bar
- org.bukkit.entity.Player
- java.sql.Connection
- .update
- Arena
- Team
- Ctx
- PaperPermissions
- GroupEdit
- Scheduler
- Cmd
- PlayerData
- EventBus
- Leaderboard
- .mm
- Npcs
- Click
- CustomItems
- Builder
- .dispatch
- Sequence
- Durations
- Nametags.java
- Cooldowns
- Randoms
- Matchmaker
- BasicCommand
- Sounds.java
- Reason
- Refreshers
- GuiLayout.java
- RateLimiter
- Scheduler.Task
- Teleports.java

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 85 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 34 edges
6. `Gui` - 31 edges
7. `Datapack` - 30 edges
8. `Shapes` - 29 edges
9. `Scheduler` - 28 edges
10. `Store` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Cmd` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (73 total, 48 thin omitted)

### Community 0 - "Vec3"
Cohesion: 0.06
Nodes (6): Cuboid, Region, Region, Region, Shapes, Vec3

### Community 1 - "org.bukkit.event.EventHandler"
Cohesion: 0.05
Nodes (5): Locations, ParticleEffect, Area, Regions, Listener

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "Database"
Cohesion: 0.07
Nodes (5): Database, PoolStats, RowMapper, DatabaseConfig, PaperDatabase

### Community 5 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 6 - "Hologram"
Cohesion: 0.08
Nodes (4): ChunkHolds, Chunk, Hologram, Recipes

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 10 - "Economy"
Cohesion: 0.13
Nodes (4): Account, Economy, Handler, VaultBridge

### Community 11 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 14 - "Format"
Cohesion: 0.12
Nodes (4): Id, Indexed, Length, Format

### Community 15 - "net.kyori.adventure.text.Component"
Cohesion: 0.13
Nodes (3): Boards, Shown, Sidebar

### Community 16 - "Gui"
Cohesion: 0.14
Nodes (3): Gui, Nav, Theme

### Community 19 - ".plugin"
Cohesion: 0.17
Nodes (3): PaperScheduler, Task, Stdlib

### Community 24 - "CommandTree"
Cohesion: 0.14
Nodes (3): CommandTree, Ctx, Fail

### Community 25 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 26 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 27 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 28 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 29 - "Structures.java"
Cohesion: 0.17
Nodes (3): BlockEntity, Schem, Structures

### Community 33 - "Listener"
Cohesion: 0.11
Nodes (6): Listener, Phase, ENDING, RUNNING, STARTING, WAITING

### Community 36 - "Prompt"
Cohesion: 0.15
Nodes (3): Pending, Prompt, Listener

### Community 40 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 50 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 67 - "Reason"
Cohesion: 0.29
Nodes (6): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 305 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Repository` connect `Repository` to `Database`, `Json.java`, `Row`, `.update`, `Economy`, `MongoRepository.java`, `Format`, `Query`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Vec3` be split into smaller, more focused modules?**
  _Cohesion score 0.0560126582278481 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Listener`, `org.bukkit.event.EventHandler`, `Json.java`, `Gui.java`, `Arena`, `Game`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Should `org.bukkit.event.EventHandler` be split into smaller, more focused modules?**
  _Cohesion score 0.05336951605608322 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Matchmaker`, `Listener`, `Reason`, `Gui.java`, `Arena`, `Team`, `Scheduler`, `Builder`, `.join`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
