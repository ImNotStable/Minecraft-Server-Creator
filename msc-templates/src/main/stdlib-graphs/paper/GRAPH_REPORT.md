
## Corpus Check
- 79 files · ~38,753 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1428 nodes · 3194 edges · 64 communities (23 shown, 41 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 183 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- MongoRepository.java
- Dialogue
- Cmd
- CommandTree
- Scheduler
- Codec
- Datapack
- Area
- Cache
- Text.java
- Vec3
- Gui
- CustomItems.java
- Economy
- DatabaseType
- ColumnType
- Redis.java
- Database
- ItemBuilder
- org.bukkit.entity.Player
- Hologram
- Sidebar
- org.bukkit.Location
- Query
- java.util.random.RandomGenerator
- Store
- Permissions
- list
- Override
- LootTable
- .update
- Repository
- Row
- Cuboid
- Arena
- Game
- Schem
- GroupEdit
- Team
- PlayerData
- EventBus
- .end
- Leaderboard
- PaperPermissions
- Builder
- Listener
- Randoms
- Matchmaker
- Sounds.java
- Migration
- Phase
- RateLimiter
- Listener
- .warmup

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
- `Shown` --references--> `Sidebar`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Sidebar.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `PaperPermissions` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperPermissions.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java

## Import Cycles
- None detected.

## Communities (64 total, 41 thin omitted)

### Community 0 - "MongoRepository.java"
Cohesion: 0.05
Nodes (9): Id, Indexed, Length, Messenger, Messenger, Subscription, Mongo, Store<> (+1 more)

### Community 1 - "Dialogue"
Cohesion: 0.06
Nodes (12): Builder, Choice, Dialogue, Page, Clicks, Npcs, PaperScheduler, Task (+4 more)

### Community 2 - "Cmd"
Cohesion: 0.06
Nodes (7): Messages, Cooldowns, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 3 - "CommandTree"
Cohesion: 0.05
Nodes (6): CommandTree, Ctx, Fail, Source, Durations, Format

### Community 4 - "Scheduler"
Cohesion: 0.06
Nodes (8): Scheduler, Task, Sequence, Scheduler.Task, Step, Bar, Job, Refreshers

### Community 5 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 6 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 7 - "Area"
Cohesion: 0.10
Nodes (3): Area, Regions, Listener

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 12 - "Gui"
Cohesion: 0.11
Nodes (4): Click, Gui, Nav, Theme

### Community 13 - "CustomItems.java"
Cohesion: 0.12
Nodes (3): CustomItems, Listener, Definition

### Community 15 - "Economy"
Cohesion: 0.13
Nodes (4): Account, Economy, Handler, VaultBridge

### Community 16 - "DatabaseType"
Cohesion: 0.08
Nodes (8): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, PaperDatabase

### Community 17 - "ColumnType"
Cohesion: 0.14
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 19 - "Database"
Cohesion: 0.12
Nodes (4): Database, DatabaseException, PoolStats, RowMapper

### Community 22 - "org.bukkit.entity.Player"
Cohesion: 0.15
Nodes (4): Boards, Shown, Players, Snapshot

### Community 27 - "java.util.random.RandomGenerator"
Cohesion: 0.12
Nodes (4): Region, Region, Region, WeightedRandom

### Community 31 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 32 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 41 - "Schem"
Cohesion: 0.25
Nodes (3): BlockEntity, Schem, Structures

### Community 46 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 47 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 58 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 306 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Repository` connect `Repository` to `MongoRepository.java`, `.update`, `Row`, `Repository.java`, `Economy`, `ColumnType`, `Redis.java`, `Database`, `Query`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `MongoRepository.java` be split into smaller, more focused modules?**
  _Cohesion score 0.05046948356807512 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Cuboid`, `Arena`, `.orient`, `org.bukkit.event.EventHandler`, `Listener`, `.addScore`, `org.bukkit.Location`, `java.util.random.RandomGenerator`, `list`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `Dialogue` be split into smaller, more focused modules?**
  _Cohesion score 0.06299603174603174 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Scheduler`, `Arena`, `Team`, `org.bukkit.event.EventHandler`, `.end`, `Builder`, `Listener`, `.addScore`, `Matchmaker`, `Phase`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.05593220338983051 - nodes in this community are weakly interconnected._
