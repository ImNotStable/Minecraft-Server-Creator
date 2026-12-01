
## Corpus Check
- 79 files · ~37,400 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1412 nodes · 3161 edges · 59 communities (23 shown, 36 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 203 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Area
- MongoRepository
- Scheduler
- Bar
- Codec
- Datapack
- Dialogue
- Database
- Structures.java
- ItemBuilder
- Cache
- Vec3
- Gui
- Hologram
- Query
- Team
- net.minecraft.network.chat.Component
- Format
- net.minecraft.server.level.ServerPlayer
- .syncSchema
- Json.java
- DatabaseType
- Override
- LootTable
- Repository
- list
- Game
- .phase
- Row
- Region
- .update
- net.minecraft.world.item.ItemStack
- Cuboid
- net.minecraft.server.level.ServerLevel
- Arena
- .end
- Messages
- EventBus
- Leaderboard
- net.minecraft.world.entity.player.Player
- ColumnType
- Id.java
- Refreshers
- Nametags.java
- Listener
- Sidebar
- Builder
- Randoms
- RateLimiter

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
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Hooks.java → src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/TickScheduler.java

## Import Cycles
- None detected.

## Communities (59 total, 36 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Area"
Cohesion: 0.06
Nodes (4): Hooks, Area, Regions, Stdlib

### Community 3 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Scheduler"
Cohesion: 0.07
Nodes (10): Pending, Prompt, Teleports, Entry, TickScheduler, Scheduler, Task, Sequence (+2 more)

### Community 5 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 6 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 7 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 8 - "Dialogue"
Cohesion: 0.09
Nodes (6): Locations, Npcs, Builder, Choice, Dialogue, Page

### Community 9 - "Database"
Cohesion: 0.10
Nodes (6): Database, DatabaseException, PoolStats, RowMapper, SqlFunction, Schema

### Community 10 - "Structures.java"
Cohesion: 0.08
Nodes (4): Sounds, Structures, BlockEntity, Schem

### Community 12 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 14 - "Gui"
Cohesion: 0.13
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 22 - ".syncSchema"
Cohesion: 0.16
Nodes (4): Change, Migration, Col, Table

### Community 25 - "DatabaseType"
Cohesion: 0.11
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 27 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 28 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 32 - ".phase"
Cohesion: 0.14
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

### Community 34 - "Region"
Cohesion: 0.16
Nodes (3): Region, Region, Region

### Community 42 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 45 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 49 - "ColumnType"
Cohesion: 0.18
Nodes (10): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+2 more)

### Community 50 - "Id.java"
Cohesion: 0.47
Nodes (3): Id, Indexed, Length

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 309 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `.phase`, `Scheduler`, `Arena`, `.end`, `Team`, `Listener`, `Builder`, `Gui.java`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.058385093167701865 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Area`, `Region`, `Scheduler`, `Cuboid`, `net.minecraft.server.level.ServerLevel`, `.orient`, `Dialogue`, `Arena`, `map`, `Hologram`, `Team`, `Listener`, `linkedhashmap`, `Gui.java`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `.update`, `Database.java`, `map`, `.syncSchema`, `DatabaseType`, `Repository`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `Area` be split into smaller, more focused modules?**
  _Cohesion score 0.0597567424643046 - nodes in this community are weakly interconnected._
