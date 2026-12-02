
## Corpus Check
- 80 files · ~39,596 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1469 nodes · 3309 edges · 77 communities (25 shown, 52 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 185 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Cmd
- MongoRepository
- Database
- .plugin
- Datapack
- org.bukkit.inventory.ItemStack
- Format
- Cache
- DatabaseType
- Vec3
- Gui
- org.bukkit.event.EventHandler
- CommandTree
- ItemBuilder
- Regions.java
- Economy
- Redis
- Dialogue
- Query
- Repository.java
- org.bukkit.Location
- list
- Text.java
- Store
- Area
- Repository
- Codec
- Override
- LootTable
- org.bukkit.entity.Player
- Permissions
- Schem
- Row
- Bar
- Region
- Hologram
- java.sql.Connection
- .update
- Arena
- Game
- Cuboid
- PaperPermissions
- GroupEdit
- Team
- Scheduler
- Sidebar
- Hologram.java
- PlayerData
- EventBus
- .end
- Leaderboard
- .mm
- Nametags.java
- Builder
- Listener
- Sequence
- Randoms
- Matchmaker
- Sounds.java
- Refreshers
- Phase
- RateLimiter
- Listener
- ChunkHolds
- Scheduler.Task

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
10. `Listener` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Hologram` --references--> `ChunkHolds`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Hologram.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/util/ChunkHolds.java
- `PaperPermissions` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperPermissions.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java

## Import Cycles
- None detected.

## Communities (77 total, 52 thin omitted)

### Community 0 - "Cmd"
Cohesion: 0.06
Nodes (7): Messages, Cooldowns, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 1 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 2 - "Database"
Cohesion: 0.07
Nodes (5): Database, PoolStats, RowMapper, DatabaseConfig, PaperDatabase

### Community 3 - ".plugin"
Cohesion: 0.09
Nodes (6): PaperScheduler, Task, Pending, Prompt, Listener, Stdlib

### Community 4 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 5 - "org.bukkit.inventory.ItemStack"
Cohesion: 0.11
Nodes (3): CustomItems, Listener, Definition

### Community 6 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 10 - "Gui"
Cohesion: 0.10
Nodes (4): Click, Gui, Nav, Theme

### Community 12 - "CommandTree"
Cohesion: 0.11
Nodes (4): CommandTree, Ctx, Fail, Source

### Community 16 - "Economy"
Cohesion: 0.13
Nodes (4): Account, Economy, Handler, VaultBridge

### Community 17 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 18 - "Dialogue"
Cohesion: 0.16
Nodes (5): Builder, Choice, Dialogue, Page, Npcs

### Community 28 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 29 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 30 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 31 - "org.bukkit.entity.Player"
Cohesion: 0.18
Nodes (3): Players, Snapshot, Teleports

### Community 34 - "Schem"
Cohesion: 0.21
Nodes (3): BlockEntity, Schem, Structures

### Community 37 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 39 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 49 - "Sidebar"
Cohesion: 0.22
Nodes (3): Boards, Shown, Sidebar

### Community 52 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 53 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 69 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 310 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **52 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `Gui.java`, `Matchmaker`, `Phase`, `Arena`, `Team`, `Scheduler`, `.end`, `Builder`, `Listener`, `.addScore`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.05593220338983051 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Gui.java`, `Region`, `Arena`, `.lerp`, `Cuboid`, `Cmd.java`, `map`, `org.bukkit.Location`, `Listener`, `.addScore`, `.orient`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Database`, `Row`, `Format`, `.update`, `Economy`, `Query`, `Repository.java`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `Database` be split into smaller, more focused modules?**
  _Cohesion score 0.07435897435897436 - nodes in this community are weakly interconnected._
