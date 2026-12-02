
## Corpus Check
- 75 files · ~36,405 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1359 nodes · 2999 edges · 60 communities (24 shown, 36 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 198 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Vec3
- net.kyori.adventure.audience.Audience
- MongoRepository
- Dialogue
- CommandTree
- net.minestom.server.coordinate.Point
- Datapack
- Cache
- Area
- Repository
- Database
- ColumnType
- Format
- Redis.java
- Redis
- Scheduler
- Gui
- ItemBuilder
- Query
- Store
- Permissions
- Team
- Text.java
- Codec
- DatabaseType
- LootTable
- list
- Override
- Game
- duration
- Definition
- Cmd.java
- MinestomScheduler
- Regions.java
- Row
- Listener
- net.minestom.server.entity.Player
- EventBus
- Gui.java
- java.sql.Connection
- .end
- .scheduler
- GroupEdit
- Leaderboard
- Schem
- Nametags.java
- Randoms
- Refreshers
- Builder
- PlayerData
- Prompt
- Migration
- .show
- RateLimiter
- Phase
- .warmup

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 86 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Gui` - 35 edges
6. `Permissions` - 32 edges
7. `Scheduler` - 30 edges
8. `Datapack` - 29 edges
9. `Shapes` - 29 edges
10. `Store` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Boards.java → src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `MinestomScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java

## Import Cycles
- None detected.

## Communities (60 total, 36 thin omitted)

### Community 0 - "Vec3"
Cohesion: 0.05
Nodes (7): Arena, Builder, Cuboid, Region, Region, Shapes, Vec3

### Community 1 - "net.kyori.adventure.audience.Audience"
Cohesion: 0.06
Nodes (5): Messages, Bar, Feedback, Sounds, Lang

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "Dialogue"
Cohesion: 0.08
Nodes (6): Dialogue, Builder, Choice, Page, Hologram, Npcs

### Community 4 - "CommandTree"
Cohesion: 0.08
Nodes (5): CommandTree, Ctx, Fail, Source, Cooldowns

### Community 5 - "net.minestom.server.coordinate.Point"
Cohesion: 0.09
Nodes (4): Locations, ParticleEffect, Structures, Schem

### Community 6 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "Area"
Cohesion: 0.11
Nodes (4): Region, Regions, Area, Presence

### Community 9 - "Repository"
Cohesion: 0.14
Nodes (4): Repository, Field, Economy, Account

### Community 10 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 11 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 12 - "Format"
Cohesion: 0.11
Nodes (4): Id, Indexed, Length, Format

### Community 15 - "Redis"
Cohesion: 0.12
Nodes (5): Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 16 - "Scheduler"
Cohesion: 0.13
Nodes (5): Scheduler, Task, Sequence, Scheduler.Task, Step

### Community 18 - "Gui"
Cohesion: 0.17
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 26 - "Codec"
Cohesion: 0.15
Nodes (3): Codec, Codec<>, FileStore

### Community 27 - "DatabaseType"
Cohesion: 0.11
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 28 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 30 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 40 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 42 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 43 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 58 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 294 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `net.minestom.server.coordinate.Point`, `Listener`, `Area`, `Repository.java`, `Team`, `list`?**
  _High betweenness centrality (0.113) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Vec3` be split into smaller, more focused modules?**
  _Cohesion score 0.05005107252298264 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Store` to `MongoRepository`, `ColumnType`, `.scheduler`, `GroupEdit`, `Redis.java`, `Repository.java`, `map`, `MongoRepository.java`, `PlayerData`, `Permissions`, `Codec`, `Override`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Should `net.kyori.adventure.audience.Audience` be split into smaller, more focused modules?**
  _Cohesion score 0.059887005649717516 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Vec3`, `Listener`, `.end`, `Repository.java`, `Scheduler`, `Builder`, `Team`, `Phase`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
