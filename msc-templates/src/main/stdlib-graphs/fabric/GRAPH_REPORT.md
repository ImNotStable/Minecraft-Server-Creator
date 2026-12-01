
## Corpus Check
- 78 files · ~36,118 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1412 nodes · 3131 edges · 68 communities (20 shown, 48 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Cache
- MongoRepository
- Codec
- Format
- Gui
- Datapack
- Vec3
- ItemBuilder
- Repository
- Database
- ColumnType
- Redis.java
- net.minecraft.server.level.ServerPlayer
- net.minecraft.network.chat.Component
- Query
- Team
- Dialogue
- Area
- DatabaseType
- LootTable
- ParticleEffect
- java.util.random.RandomGenerator
- Listener
- Game
- Stdlib.java
- Row
- .scheduler
- Bar
- Bar
- Hologram
- EventBus
- Cuboid
- Text.java
- TickScheduler
- net.kyori.adventure.audience.Audience
- Messages
- Builder
- java.sql.Connection
- Refreshers
- Leaderboard
- Schem
- Players.java
- Nametags.java
- Scheduler
- Hooks
- Menu
- Randoms
- .end
- Sequence
- Builder
- fabric/Sounds.java
- ui/Sounds.java
- Locations
- Config
- Migration
- RateLimiter
- Phase
- .start

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 99 edges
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

## Communities (68 total, 48 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (7): PlayerData, Store, WriteBehind, Permissions, Group, GroupEdit, User

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Cache"
Cohesion: 0.06
Nodes (13): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+5 more)

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 5 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 6 - "Gui"
Cohesion: 0.11
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 10 - "Repository"
Cohesion: 0.14
Nodes (4): Repository, Field, Economy, Account

### Community 11 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 12 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 16 - "net.minecraft.network.chat.Component"
Cohesion: 0.13
Nodes (3): Feedback, Sidebar, State

### Community 19 - "Dialogue"
Cohesion: 0.19
Nodes (5): Npcs, Dialogue, Builder, Choice, Page

### Community 20 - "Area"
Cohesion: 0.19
Nodes (3): Regions, Area, Region

### Community 21 - "DatabaseType"
Cohesion: 0.11
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 22 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 25 - "java.util.random.RandomGenerator"
Cohesion: 0.13
Nodes (3): Region, Region, WeightedRandom

### Community 38 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 45 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 56 - ".end"
Cohesion: 0.27
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 66 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 301 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Database` connect `Database` to `Migration`, `Permissions`, `Format`, `Repository`, `ColumnType`, `java.sql.Connection`, `DatabaseType`, `Npcs.java`, `Repository.java`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.0517503805175038 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Phase`, `Builder`, `Team`, `Scheduler`, `.end`, `Listener`, `Builder`, `list`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.053830227743271224 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Hologram`, `Cuboid`, `Builder`, `map`, `net.minecraft.server.level.ServerPlayer`, `.orient`, `Team`, `Area`, `Npcs.java`, `ParticleEffect`, `java.util.random.RandomGenerator`, `Listener`, `list`, `Repository.java`, `Locations`?**
  _High betweenness centrality (0.097) - this node is a cross-community bridge._
- **Should `Cache` be split into smaller, more focused modules?**
  _Cohesion score 0.05952380952380952 - nodes in this community are weakly interconnected._
