
## Corpus Check
- 80 files · ~38,990 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1438 nodes · 3246 edges · 72 communities (23 shown, 49 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository.java
- Bar
- Datapack
- Redis
- DatabaseType
- Cache
- Hologram
- Vec3
- Structures.java
- list
- Database
- Gui
- Dialogue
- Query
- Team
- Format
- ItemBuilder.java
- Scheduler
- Codec
- LootTable
- Json.java
- Override
- net.minecraft.network.chat.Component
- Game
- Area
- .phase
- Repository
- Row
- .scheduler
- Region
- Stdlib.java
- Regions.java
- Cuboid
- DatabaseConfig
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- net.minecraft.server.level.ServerPlayer
- .update
- Task
- Regions
- Hooks
- Players
- Arena
- .end
- Bar
- net.minecraft.world.entity.player.Player
- Messages
- EventBus
- Leaderboard
- Refreshers
- forge/Feedback.java
- Nametags.java
- Listener
- Sidebar
- Builder
- Randoms
- .apply
- RateLimiter
- .warmup

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 100 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Gui` - 39 edges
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

## Communities (72 total, 49 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "MongoRepository.java"
Cohesion: 0.07
Nodes (6): Id, Indexed, Length, Mongo, Store<>, MongoRepository

### Community 3 - "Bar"
Cohesion: 0.07
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 5 - "Redis"
Cohesion: 0.07
Nodes (8): Messenger, Messenger, Subscription, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 6 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "Hologram"
Cohesion: 0.10
Nodes (3): Chunk, Hologram, ChunkHolds

### Community 11 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, BlockEntity, Schem

### Community 13 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 14 - "Gui"
Cohesion: 0.13
Nodes (4): Gui, Nav, Theme, GuiLayout

### Community 15 - "Dialogue"
Cohesion: 0.18
Nodes (5): Npcs, Builder, Choice, Dialogue, Page

### Community 22 - "Scheduler"
Cohesion: 0.15
Nodes (4): Scheduler, Sequence, Scheduler.Task, Step

### Community 23 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 24 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 26 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 30 - ".phase"
Cohesion: 0.14
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

### Community 34 - "Region"
Cohesion: 0.16
Nodes (3): Region, Region, Region

### Community 40 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 44 - "Task"
Cohesion: 0.29
Nodes (3): Entry, TickScheduler, Task

### Community 49 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 53 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 313 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **49 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Region`, `Regions.java`, `Cuboid`, `net.minecraft.server.level.ServerLevel`, `Hologram`, `.warmup`, `.orient`, `list`, `Regions`, `Arena`, `Team`, `Listener`, `uuid`, `Npcs.java`, `Area`?**
  _High betweenness centrality (0.125) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05754527162977867 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `MongoRepository.java`, `DatabaseType`, `.update`, `Database`, `Query`, `uuid`, `Json.java`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.056189640035118525 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Task`, `Arena`, `Team`, `.end`, `uuid`, `Scheduler`, `Listener`, `.phase`, `Builder`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `MongoRepository.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06578947368421052 - nodes in this community are weakly interconnected._
