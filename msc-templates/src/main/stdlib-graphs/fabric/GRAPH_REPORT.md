
## Corpus Check
- 76 files · ~35,297 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1388 nodes · 3074 edges · 63 communities (24 shown, 39 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 201 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- CommandTree
- Permissions
- Bar
- MongoRepository
- Codec
- Dialogue
- Datapack
- Vec3
- ItemBuilder
- Cache
- Format
- Repository
- Database
- ColumnType
- Redis.java
- Area
- net.minecraft.server.level.ServerPlayer
- DatabaseType
- Query
- list
- net.minecraft.world.item.ItemStack
- LootTable
- Override
- Game
- Scheduler
- Bar
- .scheduler
- Listener
- Stdlib.java
- Row
- Hologram
- ParticleEffect
- Messages
- EventBus
- Cuboid
- Gui.java
- java.sql.Connection
- Builder
- Team
- Players.java
- Menu
- Leaderboard
- Schem
- Nametags.java
- Task
- Hooks
- Randoms
- Builder
- Override
- Matchmaker
- Migration
- Locations
- RateLimiter
- Phase
- .warmup
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 99 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Permissions` - 32 edges
6. `Datapack` - 31 edges
7. `CommandTree` - 29 edges
8. `Shapes` - 29 edges
9. `Gui` - 27 edges
10. `Store` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Bar` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Hooks.java → src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/TickScheduler.java
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java

## Import Cycles
- None detected.

## Communities (63 total, 39 thin omitted)

### Community 0 - "CommandTree"
Cohesion: 0.05
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 1 - "Permissions"
Cohesion: 0.05
Nodes (7): PlayerData, Store, WriteBehind, Permissions, Group, GroupEdit, User

### Community 2 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 5 - "Dialogue"
Cohesion: 0.08
Nodes (7): CustomItems, Definition, Npcs, Dialogue, Builder, Choice, Page

### Community 6 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 12 - "Repository"
Cohesion: 0.13
Nodes (4): Repository, Field, Economy, Account

### Community 13 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, RowMapper

### Community 14 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 16 - "Area"
Cohesion: 0.16
Nodes (3): Regions, Area, Region

### Community 17 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.16
Nodes (3): Feedback, Sidebar, State

### Community 18 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 23 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.19
Nodes (4): Gui, GuiClick, Nav, Theme

### Community 24 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 26 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 27 - "Game"
Cohesion: 0.16
Nodes (8): Game, Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 28 - "Scheduler"
Cohesion: 0.17
Nodes (3): Scheduler, Sequence, Step

### Community 37 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 40 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 49 - "Task"
Cohesion: 0.38
Nodes (3): TickScheduler, Entry, Task

### Community 60 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 300 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **39 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Hologram`, `ParticleEffect`, `Dialogue`, `Cuboid`, `Builder`, `map`, `.addScore`, `Area`, `Builder`, `Override`, `.orient`, `Locations`, `.warmup`, `Listener`?**
  _High betweenness centrality (0.122) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.051643192488262914 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `java.sql.Connection`, `Format`, `map`, `Repository`, `ColumnType`, `DatabaseType`, `MongoRepository.java`, `Migration`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.0528169014084507 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Builder`, `Team`, `map`, `.addScore`, `Scheduler`, `Task`, `Matchmaker`, `Phase`, `Listener`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.06262626262626263 - nodes in this community are weakly interconnected._
