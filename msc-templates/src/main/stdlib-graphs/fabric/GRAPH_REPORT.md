
## Corpus Check
- 74 files · ~33,107 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1308 nodes · 2891 edges · 62 communities (22 shown, 40 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 192 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Bar
- MongoRepository
- Codec
- DatabaseType
- Datapack
- Format
- Cache
- Vec3
- net.minecraft.server.level.ServerPlayer
- Database
- Scheduler
- Area
- Task
- Dialogue
- Query
- Team
- net.minecraft.world.item.ItemStack
- Override
- LootTable
- Repository
- Game
- Sidebar.java
- Json.java
- Gui
- list
- Stdlib.java
- Hologram
- Row
- Listener
- java.sql.Connection
- Cuboid
- ParticleEffect
- .update
- .end
- Messages
- EventBus
- Arena
- Leaderboard
- DatabaseConfig
- Override
- Bar
- net.minecraft.network.chat.Component
- Hooks
- Menu
- .left
- Builder
- fabric/Sounds.java
- Players
- Randoms
- Phase
- RateLimiter

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 96 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 33 edges
6. `Datapack` - 30 edges
7. `Shapes` - 29 edges
8. `Scheduler` - 27 edges
9. `CommandTree` - 26 edges
10. `Store` - 26 edges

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

## Communities (62 total, 40 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 5 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 6 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 7 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.11
Nodes (3): CustomItems, Definition, Locations

### Community 11 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 13 - "Scheduler"
Cohesion: 0.13
Nodes (4): Scheduler, Sequence, Scheduler.Task, Step

### Community 14 - "Area"
Cohesion: 0.17
Nodes (3): Area, Regions, Region

### Community 15 - "Task"
Cohesion: 0.16
Nodes (4): Teleports, Entry, TickScheduler, Task

### Community 16 - "Dialogue"
Cohesion: 0.18
Nodes (5): Npcs, Builder, Choice, Dialogue, Page

### Community 21 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 22 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 29 - "Gui"
Cohesion: 0.19
Nodes (3): Gui, GuiClick, Nav

### Community 35 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 40 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 42 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 59 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 289 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Hologram`, `Listener`, `Cuboid`, `ParticleEffect`, `net.minecraft.server.level.ServerPlayer`, `Arena`, `map`, `Area`, `Task`, `Override`, `Team`, `Datapack.java`, `.orient`, `Gui.java`, `.lerp`?**
  _High betweenness centrality (0.136) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05714285714285714 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `Codec`, `MongoRepository.java`, `DatabaseType`, `map`, `Override`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.056189640035118525 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `MongoRepository.java`, `DatabaseType`, `.update`, `Format`, `Database`, `Query`, `Json.java`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.06009783368273934 - nodes in this community are weakly interconnected._
