
## Corpus Check
- 80 files · ~39,388 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1494 nodes · 3346 edges · 68 communities (28 shown, 40 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 204 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Regions.java
- MongoRepository.java
- Codec
- Datapack
- Vec3
- Format
- .mm
- Cache
- DatabaseType
- Database
- Definition
- Hologram
- ItemBuilder
- ColumnType
- Structures.java
- Repository
- Team
- org.bukkit.inventory.ItemStack
- Scheduler
- list
- Json.java
- CommandTree
- Game
- org.bukkit.entity.Player
- org.bukkit.Location
- Query
- PaperScheduler
- Sidebar
- Text.java
- Store
- LootTable
- Cmd.java
- Messages
- Override
- Dialogue
- java.sql.Connection
- Row
- Permissions
- Listener
- PaperPermissions
- EventBus
- Ctx
- PlayerData
- Builder
- Cuboid
- Schem
- Gui.java
- Cmd
- GroupEdit
- .end
- Prompt
- Leaderboard
- .plugin
- Cooldowns
- Randoms
- .dispatch
- Override
- Migration
- Refreshers
- BasicCommand
- RateLimiter
- Phase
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
- `Cmd` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Listener` --implements--> `Listener`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java

## Import Cycles
- None detected.

## Communities (68 total, 40 thin omitted)

### Community 0 - "Regions.java"
Cohesion: 0.05
Nodes (4): Region, Regions, Area, Listener

### Community 1 - "MongoRepository.java"
Cohesion: 0.05
Nodes (9): Id, Indexed, Length, Messenger, Messenger, Subscription, Mongo, Store<> (+1 more)

### Community 2 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 3 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 5 - "Format"
Cohesion: 0.08
Nodes (3): Format, VaultBridge, Handler

### Community 6 - ".mm"
Cohesion: 0.10
Nodes (3): Bar, Feedback, Sounds

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "DatabaseType"
Cohesion: 0.09
Nodes (8): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, PaperDatabase

### Community 9 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 10 - "Definition"
Cohesion: 0.11
Nodes (3): CustomItems, Definition, Listener

### Community 11 - "Hologram"
Cohesion: 0.10
Nodes (3): ChunkHolds, Hologram, Chunk

### Community 13 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 15 - "Repository"
Cohesion: 0.16
Nodes (4): Repository, Field, Economy, Account

### Community 18 - "org.bukkit.inventory.ItemStack"
Cohesion: 0.15
Nodes (4): Gui, Click, Nav, Theme

### Community 19 - "Scheduler"
Cohesion: 0.13
Nodes (5): Scheduler, Task, Sequence, Step, Teleports

### Community 22 - "CommandTree"
Cohesion: 0.11
Nodes (3): CommandTree, Ctx, Fail

### Community 24 - "org.bukkit.entity.Player"
Cohesion: 0.16
Nodes (3): Nametags, Players, Snapshot

### Community 27 - "PaperScheduler"
Cohesion: 0.14
Nodes (3): PaperScheduler, Task, Stdlib

### Community 28 - "Sidebar"
Cohesion: 0.13
Nodes (3): Boards, Shown, Sidebar

### Community 31 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 35 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 36 - "Dialogue"
Cohesion: 0.22
Nodes (4): Dialogue, Builder, Choice, Page

### Community 37 - "java.sql.Connection"
Cohesion: 0.19
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 42 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 47 - "Schem"
Cohesion: 0.25
Nodes (3): Schem, BlockEntity, Structures

### Community 51 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 52 - "Prompt"
Cohesion: 0.19
Nodes (3): Prompt, Listener, Pending

### Community 66 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 309 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Regions.java`, `Builder`, `Cuboid`, `Team`, `list`, `Game`, `uuid`, `org.bukkit.Location`, `Override`, `.orient`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Regions.java` be split into smaller, more focused modules?**
  _Cohesion score 0.05160662122687439 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Phase`, `Listener`, `Builder`, `Team`, `.end`, `Scheduler`, `uuid`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `MongoRepository.java` be split into smaller, more focused modules?**
  _Cohesion score 0.050721954831543875 - nodes in this community are weakly interconnected._
- **Why does `Datapack` connect `Datapack` to `Cmd.java`, `list`, `Structures.java`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `Codec` be split into smaller, more focused modules?**
  _Cohesion score 0.06561085972850679 - nodes in this community are weakly interconnected._
