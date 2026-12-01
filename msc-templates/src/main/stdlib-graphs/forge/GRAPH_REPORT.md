
## Corpus Check
- 74 files · ~33,562 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1315 nodes · 2931 edges · 58 communities (27 shown, 31 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 192 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Vec3
- Permissions
- CommandTree
- MongoRepository
- Scheduler
- Bar
- Datapack
- Format
- Cache
- Repository
- Redis
- Team
- Database
- ColumnType
- Datapack.java
- net.minecraft.server.level.ServerPlayer
- Area
- Hooks
- DatabaseType
- Query
- net.minecraft.network.chat.Component
- list
- net.minecraft.world.item.ItemStack
- Dialogue
- Codec
- Override
- LootTable
- .scheduler
- Json.java
- Row
- Gui
- Messages
- java.sql.Connection
- GuiClick
- Game
- Task
- Players.java
- .end
- EventBus
- Leaderboard
- Listener
- Sidebar
- Builder
- Randoms
- .phase
- Migration
- RateLimiter
- .warmup

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 96 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 33 edges
6. `Datapack` - 30 edges
7. `Shapes` - 29 edges
8. `Scheduler` - 27 edges
9. `Gui` - 26 edges
10. `CommandTree` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Bar` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Hooks.java → src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/TickScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (58 total, 31 thin omitted)

### Community 0 - "Vec3"
Cohesion: 0.05
Nodes (7): Arena, Builder, Cuboid, Region, Region, Shapes, Vec3

### Community 1 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 2 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 3 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Scheduler"
Cohesion: 0.06
Nodes (6): Hologram, ParticleEffect, Scheduler, Sequence, Scheduler.Task, Step

### Community 5 - "Bar"
Cohesion: 0.07
Nodes (4): Text, Bar, Feedback, Sounds

### Community 6 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 7 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 9 - "Repository"
Cohesion: 0.14
Nodes (4): Field, Repository, Account, Economy

### Community 10 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 12 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 13 - "ColumnType"
Cohesion: 0.14
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 15 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.12
Nodes (4): Definition, Locations, Npcs, Sounds

### Community 16 - "Area"
Cohesion: 0.17
Nodes (3): Area, Regions, Region

### Community 18 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 23 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 24 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 25 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 27 - ".scheduler"
Cohesion: 0.13
Nodes (3): Pending, Prompt, Stdlib

### Community 33 - "Gui"
Cohesion: 0.19
Nodes (3): Gui, Nav, Theme

### Community 36 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 39 - "Task"
Cohesion: 0.27
Nodes (3): Entry, TickScheduler, Task

### Community 41 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 43 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 53 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 282 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **31 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `uuid`, `Scheduler`, `Gui.java`, `Team`, `Listener`, `net.minecraft.server.level.ServerPlayer`, `Area`, `list`, `.warmup`, `map`?**
  _High betweenness centrality (0.143) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Vec3` be split into smaller, more focused modules?**
  _Cohesion score 0.05041797283176593 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `uuid`, `MongoRepository`, `Redis`, `ColumnType`, `Codec`, `Override`, `MongoRepository.java`, `map`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Vec3`, `uuid`, `Scheduler`, `Task`, `.end`, `Team`, `Listener`, `.start`, `Builder`, `.phase`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05920745920745921 - nodes in this community are weakly interconnected._
