
## Corpus Check
- 79 files · ~37,308 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1412 nodes · 3156 edges · 68 communities (23 shown, 45 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 203 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Gui
- Bar
- Datapack
- Database
- Structures.java
- ItemBuilder
- Format
- Cache
- Vec3
- Area
- DatabaseType
- Hologram
- Query
- Team
- list
- MongoRepository
- Scheduler
- Task
- Dialogue
- Codec
- Override
- LootTable
- net.minecraft.server.level.ServerPlayer
- Json.java
- net.minecraft.server.level.ServerLevel
- Mongo
- Repository
- Game
- Stdlib.java
- .phase
- Row
- Region
- .update
- net.minecraft.world.item.ItemStack
- Cuboid
- Override
- Players.java
- Arena
- .end
- Redis
- Messages
- EventBus
- Messenger
- Leaderboard
- Bar
- DatabaseConfig
- net.minecraft.network.chat.Component
- Hooks
- ColumnType
- Nametags.java
- Listener
- Sidebar
- .left
- Builder
- Randoms
- Migration
- RateLimiter
- Locations.java

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 98 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Gui` - 38 edges
6. `Permissions` - 33 edges
7. `Datapack` - 30 edges
8. `Scheduler` - 30 edges
9. `Shapes` - 29 edges
10. `CommandTree` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Bar` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Hooks.java → src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/TickScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (68 total, 45 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Gui"
Cohesion: 0.07
Nodes (8): Gui, GuiClick, Menu, Nav, Theme, GuiLayout, Job, Refreshers

### Community 3 - "Bar"
Cohesion: 0.07
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 5 - "Database"
Cohesion: 0.10
Nodes (6): Database, DatabaseException, PoolStats, RowMapper, SqlFunction, Schema

### Community 6 - "Structures.java"
Cohesion: 0.08
Nodes (4): Sounds, Structures, BlockEntity, Schem

### Community 8 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 13 - "DatabaseType"
Cohesion: 0.13
Nodes (8): DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, Col, Table

### Community 20 - "Scheduler"
Cohesion: 0.15
Nodes (4): Scheduler, Sequence, Scheduler.Task, Step

### Community 21 - "Task"
Cohesion: 0.19
Nodes (3): Entry, TickScheduler, Task

### Community 22 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 23 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 24 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 25 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 33 - ".phase"
Cohesion: 0.14
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

### Community 37 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 42 - "Override"
Cohesion: 0.22
Nodes (3): JedisPubSub, Messenger, Store<>

### Community 45 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 48 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 49 - "Messenger"
Cohesion: 0.23
Nodes (3): Messenger, Messenger, Subscription

### Community 56 - "ColumnType"
Cohesion: 0.18
Nodes (10): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+2 more)

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 311 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **45 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Locations.java`, `Gui.java`, `Listener`, `Region`, `Cuboid`, `.orient`, `map`, `Area`, `Arena`, `Hologram`, `Team`, `Redis.java`, `net.minecraft.server.level.ServerPlayer`, `net.minecraft.server.level.ServerLevel`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05714285714285714 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `Migration`, `.update`, `Format`, `DatabaseType`, `Redis.java`, `DatabaseConfig`, `Database.java`, `Repository`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.054244306418219465 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `Database`, `.update`, `Format`, `DatabaseType`, `Query`, `list`, `Json.java`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Should `Gui` be split into smaller, more focused modules?**
  _Cohesion score 0.06531204644412192 - nodes in this community are weakly interconnected._
