
## Corpus Check
- 80 files · ~39,552 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1506 nodes · 3381 edges · 64 communities (25 shown, 39 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 204 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- .plugin
- MongoRepository.java
- Cmd
- Cache
- Codec
- Format
- DatabaseType
- Database
- .mm
- CommandTree
- Vec3
- Cmd.java
- Datapack
- ItemBuilder
- Hologram
- org.bukkit.inventory.ItemStack
- Repository
- Definition
- list
- Area
- Scheduler
- org.bukkit.entity.Player
- net.kyori.adventure.text.Component
- org.bukkit.Location
- Game
- Query
- Listener
- Permissions
- Json.java
- Store
- Team
- LootTable
- org.bukkit.event.EventHandler
- Schem
- Row
- java.sql.Connection
- EventBus
- Cuboid
- PlayerData
- GroupEdit
- Builder
- Leaderboard
- Override
- Randoms
- Builder
- Listener
- Config
- Migration
- Refreshers
- RateLimiter
- .config
- PaperPermissions
- Phase
- Reason
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 88 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Permissions` - 33 edges
6. `Gui` - 32 edges
7. `Datapack` - 31 edges
8. `Shapes` - 29 edges
9. `Scheduler` - 28 edges
10. `Store` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Listener` --implements--> `Listener`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `PaperPermissions` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperPermissions.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java

## Import Cycles
- None detected.

## Communities (64 total, 39 thin omitted)

### Community 0 - ".plugin"
Cohesion: 0.05
Nodes (13): Dialogue, Builder, Choice, Page, Npcs, Clicks, Hooks, PaperScheduler (+5 more)

### Community 1 - "MongoRepository.java"
Cohesion: 0.05
Nodes (9): Id, Indexed, Length, Messenger, Messenger, Subscription, Mongo, Store<> (+1 more)

### Community 2 - "Cmd"
Cohesion: 0.05
Nodes (7): Messages, Cooldowns, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 3 - "Cache"
Cohesion: 0.06
Nodes (13): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+5 more)

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 5 - "Format"
Cohesion: 0.06
Nodes (4): Durations, Format, VaultBridge, Handler

### Community 6 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 7 - "Database"
Cohesion: 0.08
Nodes (4): Database, PoolStats, RowMapper, DatabaseConfig

### Community 8 - ".mm"
Cohesion: 0.10
Nodes (3): Bar, Feedback, Sounds

### Community 10 - "CommandTree"
Cohesion: 0.09
Nodes (4): CommandTree, Ctx, Fail, Source

### Community 15 - "Hologram"
Cohesion: 0.09
Nodes (3): ChunkHolds, Hologram, Chunk

### Community 16 - "org.bukkit.inventory.ItemStack"
Cohesion: 0.13
Nodes (4): Gui, Click, Nav, Theme

### Community 17 - "Repository"
Cohesion: 0.15
Nodes (4): Repository, Field, Economy, Account

### Community 19 - "Definition"
Cohesion: 0.11
Nodes (3): CustomItems, Definition, Listener

### Community 21 - "Area"
Cohesion: 0.11
Nodes (3): Region, Regions, Area

### Community 22 - "Scheduler"
Cohesion: 0.13
Nodes (5): Scheduler, Task, Sequence, Step, Teleports

### Community 23 - "org.bukkit.entity.Player"
Cohesion: 0.15
Nodes (3): Nametags, Players, Snapshot

### Community 24 - "net.kyori.adventure.text.Component"
Cohesion: 0.13
Nodes (3): Boards, Shown, Sidebar

### Community 26 - "Game"
Cohesion: 0.12
Nodes (3): Game, Winner, Matchmaker

### Community 33 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 36 - "Schem"
Cohesion: 0.21
Nodes (3): Schem, BlockEntity, Structures

### Community 38 - "java.sql.Connection"
Cohesion: 0.22
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 39 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 61 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

### Community 62 - "Reason"
Cohesion: 0.40
Nodes (5): Reason, LAST_STANDING, SCORE, STOPPED, TIME

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 313 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **39 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Team`, `Repository.java`, `Cuboid`, `.orient`, `Builder`, `Override`, `list`, `Builder`, `Area`, `org.bukkit.Location`, `Listener`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `.plugin` be split into smaller, more focused modules?**
  _Cohesion score 0.05189189189189189 - nodes in this community are weakly interconnected._
- **Why does `Datapack` connect `Datapack` to `Structures.java`, `Format`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `MongoRepository.java` be split into smaller, more focused modules?**
  _Cohesion score 0.05046948356807512 - nodes in this community are weakly interconnected._
- **Why does `Scheduler` connect `Scheduler` to `.plugin`, `Repository.java`, `.mm`, `Cmd.java`, `Builder`, `Redis.java`, `Refreshers`, `org.bukkit.Location`, `Game`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.05081585081585081 - nodes in this community are weakly interconnected._
