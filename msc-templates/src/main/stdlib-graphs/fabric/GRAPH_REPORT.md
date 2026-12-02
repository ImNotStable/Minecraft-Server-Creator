
## Corpus Check
- 80 files · ~38,995 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1482 nodes · 3325 edges · 70 communities (21 shown, 49 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 216 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Regions
- CommandTree
- Bar
- MongoRepository
- Codec
- ColumnType
- Hologram
- Gui
- Cache
- Format
- Repository
- Datapack
- ItemBuilder
- Vec3
- Dialogue
- Database
- Structures.java
- Json.java
- Permissions
- Query
- list
- LootTable
- java.sql.Connection
- Override
- Store
- Region
- Sidebar.java
- net.minecraft.network.chat.Component
- Row
- net.minecraft.server.level.ServerPlayer
- Game
- Listener
- net.minecraft.server.level.ServerLevel
- TickScheduler
- EventBus
- Bar
- Messages
- PlayerData
- Builder
- Team
- Cuboid
- Players
- .end
- Menu
- GroupEdit
- Scheduler
- Leaderboard
- Nametags.java
- .repeat
- Randoms
- fabric/Sounds.java
- Sequence
- Builder
- Refreshers
- Config
- Migration
- Locations
- Prompt
- RateLimiter
- Phase
- .warmup
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 103 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Gui` - 40 edges
5. `Repository` - 40 edges
6. `Permissions` - 32 edges
7. `Datapack` - 31 edges
8. `Scheduler` - 30 edges
9. `CommandTree` - 29 edges
10. `Shapes` - 29 edges

## Surprising Connections (you probably didn't know these)
- `Bar` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Hooks.java → src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/TickScheduler.java

## Import Cycles
- None detected.

## Communities (70 total, 49 thin omitted)

### Community 0 - "Regions"
Cohesion: 0.05
Nodes (5): Hooks, Regions, Area, Position, Stdlib

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 5 - "ColumnType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 6 - "Hologram"
Cohesion: 0.09
Nodes (3): Hologram, Chunk, ChunkHolds

### Community 7 - "Gui"
Cohesion: 0.10
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 9 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 10 - "Repository"
Cohesion: 0.12
Nodes (4): Repository, Field, Economy, Account

### Community 15 - "Dialogue"
Cohesion: 0.13
Nodes (5): Npcs, Dialogue, Builder, Choice, Page

### Community 16 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, DatabaseConfig

### Community 17 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, Schem, BlockEntity

### Community 23 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 25 - "java.sql.Connection"
Cohesion: 0.17
Nodes (4): DatabaseException, RowMapper, SqlFunction, Schema

### Community 26 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 28 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 37 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 46 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 66 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 322 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **49 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Regions`, `Listener`, `net.minecraft.server.level.ServerLevel`, `.warmup`, `Hologram`, `Gui.java`, `Builder`, `Cuboid`, `map`, `Dialogue`, `.orient`, `linkedhashmap`, `.addScore`, `Region`, `Locations`?**
  _High betweenness centrality (0.119) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Regions` be split into smaller, more focused modules?**
  _Cohesion score 0.05333333333333334 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `Phase`, `Gui.java`, `Builder`, `Team`, `.end`, `Scheduler`, `.addScore`, `Builder`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.054244306418219465 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `ColumnType`, `Format`, `Database`, `Json.java`, `Query`, `Repository.java`, `Row`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.06262626262626263 - nodes in this community are weakly interconnected._
