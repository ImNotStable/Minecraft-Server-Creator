
## Corpus Check
- 76 files · ~35,292 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1385 nodes · 3075 edges · 67 communities (23 shown, 44 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 201 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository
- Bar
- Codec
- Datapack
- Cache
- Format
- Vec3
- ParticleEffect
- Repository
- Database
- ColumnType
- Area
- Json.java
- Query
- net.minecraft.world.item.ItemStack
- DatabaseType
- LootTable
- net.minecraft.server.level.ServerPlayer
- ItemBuilder
- Scheduler
- Override
- Dialogue
- Gui.java
- list
- Sidebar.java
- Row
- Game
- Listener
- net.minecraft.network.chat.Component
- EventBus
- Messages
- Builder
- Team
- Cuboid
- Stdlib.java
- java.sql.Connection
- Task
- .scheduler
- .init
- .end
- Leaderboard
- forge/Feedback.java
- Schem
- Hooks
- Snapshot
- GuiClick
- Nametags.java
- Randoms
- Override
- Builder
- Locations
- Migration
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

## Communities (67 total, 44 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (7): PlayerData, Store, WriteBehind, Permissions, Group, GroupEdit, User

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 5 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 6 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 7 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 10 - "Repository"
Cohesion: 0.14
Nodes (4): Repository, Field, Economy, Account

### Community 11 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 12 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 14 - "Area"
Cohesion: 0.15
Nodes (3): Regions, Area, Region

### Community 18 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.18
Nodes (3): Gui, Nav, Theme

### Community 19 - "DatabaseType"
Cohesion: 0.11
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 20 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 23 - "Scheduler"
Cohesion: 0.16
Nodes (3): Scheduler, Sequence, Step

### Community 24 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 25 - "Dialogue"
Cohesion: 0.23
Nodes (4): Dialogue, Builder, Choice, Page

### Community 34 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 43 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 44 - "Task"
Cohesion: 0.30
Nodes (3): TickScheduler, Entry, Task

### Community 47 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 64 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 297 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **44 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `.warmup`, `Builder`, `Cuboid`, `.orient`, `ParticleEffect`, `map`, `Area`, `Redis.java`, `net.minecraft.server.level.ServerPlayer`, `.addScore`, `Override`, `Locations`?**
  _High betweenness centrality (0.124) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.053208137715179966 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `Format`, `Repository`, `java.sql.Connection`, `ColumnType`, `Redis.java`, `DatabaseType`, `Database.java`, `Migration`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.054987212276214836 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `Phase`, `Builder`, `Team`, `Task`, `.end`, `Redis.java`, `Scheduler`, `.addScore`, `Builder`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06262626262626263 - nodes in this community are weakly interconnected._
