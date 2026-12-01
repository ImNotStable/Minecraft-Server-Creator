
## Corpus Check
- 78 files · ~36,619 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1435 nodes · 3191 edges · 74 communities (20 shown, 54 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Area
- Datapack
- MongoRepository
- Codec
- Cache
- Repository
- Vec3
- MongoRepository.java
- Database
- Gui
- ColumnType
- net.minecraft.server.level.ServerPlayer
- list
- DatabaseType
- Query
- LootTable
- ItemBuilder
- Hologram
- Override
- Dialogue
- Text.java
- Bar
- Bar
- Row
- Format
- Game
- Listener
- ParticleEffect
- EventBus
- Players.java
- TickScheduler
- Messages
- Builder
- Team
- Cuboid
- java.sql.Connection
- .end
- Gui.java
- net.minecraft.network.chat.Component
- net.kyori.adventure.audience.Audience
- Scheduler
- Leaderboard
- Format.java
- Schem
- Refreshers
- net.minecraft.world.entity.player.Player
- Override
- Id.java
- Randoms
- Sequence
- Sidebar
- Builder
- CustomItems
- ui/Sounds.java
- Locations
- Migration
- RateLimiter
- Prompt
- Phase
- .warmup
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 101 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Gui` - 39 edges
6. `Permissions` - 32 edges
7. `Datapack` - 31 edges
8. `CommandTree` - 29 edges
9. `Shapes` - 29 edges
10. `Scheduler` - 29 edges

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

## Communities (74 total, 54 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (7): PlayerData, Store, WriteBehind, Permissions, Group, GroupEdit, User

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Area"
Cohesion: 0.05
Nodes (5): Hooks, Regions, Area, Stdlib, Region

### Community 3 - "Datapack"
Cohesion: 0.06
Nodes (5): Nametags, Recipes, Config, Validated, Datapack

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 6 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 7 - "Repository"
Cohesion: 0.13
Nodes (4): Repository, Field, Economy, Account

### Community 10 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, RowMapper

### Community 11 - "Gui"
Cohesion: 0.14
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 12 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 17 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 19 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 22 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 23 - "Dialogue"
Cohesion: 0.23
Nodes (4): Dialogue, Builder, Choice, Page

### Community 33 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 42 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 43 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 55 - "Id.java"
Cohesion: 0.47
Nodes (3): Id, Indexed, Length

### Community 70 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 308 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **54 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `ParticleEffect`, `Locations`, `Area`, `Hologram.java`, `Builder`, `.lerp`, `.warmup`, `Regions.java`, `Cuboid`, `net.minecraft.server.level.ServerPlayer`, `list`, `Hologram`, `.addScore`, `Override`, `.orient`, `Listener`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.053208137715179966 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `MongoRepository.java`, `Database`, `ColumnType`, `Query`, `Repository.java`, `Row`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.054987212276214836 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Builder`, `Phase`, `Team`, `Regions.java`, `.end`, `Scheduler`, `.addScore`, `Builder`, `Listener`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `Area` be split into smaller, more focused modules?**
  _Cohesion score 0.051360842844600525 - nodes in this community are weakly interconnected._
