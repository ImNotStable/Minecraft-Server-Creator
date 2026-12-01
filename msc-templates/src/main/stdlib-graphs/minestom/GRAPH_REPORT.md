
## Corpus Check
- 72 files · ~34,302 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1314 nodes · 2887 edges · 56 communities (26 shown, 30 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 186 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- net.kyori.adventure.audience.Audience
- net.minestom.server.instance.Instance
- Dialogue
- Redis
- MongoRepository
- Datapack
- Cache
- Format
- Vec3
- Repository
- Database
- ColumnType
- net.minestom.server.item.ItemStack
- Team
- Scheduler
- Query
- Codec
- ItemBuilder
- .events
- DatabaseType
- LootTable
- Json.java
- MinestomScheduler
- Override
- Definition
- net.minestom.server.entity.Player
- Listener
- list
- Row
- Game
- EventBus
- Cuboid
- java.sql.Connection
- .end
- Leaderboard
- Schem
- Nametags.java
- Builder
- Override
- Randoms
- Builder
- Text
- Migration
- Region
- RateLimiter
- Phase

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 86 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Permissions` - 32 edges
6. `Datapack` - 29 edges
7. `Shapes` - 29 edges
8. `Store` - 27 edges
9. `Scheduler` - 27 edges
10. `ItemBuilder` - 25 edges

## Surprising Connections (you probably didn't know these)
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `MinestomScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Stdlib` --references--> `MinestomScheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Stdlib.java → src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java
- `Pending` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Prompt.java → src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java

## Import Cycles
- None detected.

## Communities (56 total, 30 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Permissions, Group, GroupEdit, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "net.kyori.adventure.audience.Audience"
Cohesion: 0.06
Nodes (5): Messages, Bar, Feedback, Sounds, Lang

### Community 3 - "net.minestom.server.instance.Instance"
Cohesion: 0.06
Nodes (6): Locations, ParticleEffect, Regions, Area, Structures, Schem

### Community 4 - "Dialogue"
Cohesion: 0.08
Nodes (6): Dialogue, Builder, Choice, Page, Hologram, Npcs

### Community 5 - "Redis"
Cohesion: 0.08
Nodes (8): Messenger, Messenger, Subscription, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 6 - "MongoRepository"
Cohesion: 0.09
Nodes (3): Mongo, Store<>, MongoRepository

### Community 7 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 9 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 11 - "Repository"
Cohesion: 0.14
Nodes (4): Repository, Field, Economy, Account

### Community 12 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 13 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 15 - "net.minestom.server.item.ItemStack"
Cohesion: 0.16
Nodes (5): Gui, GuiClick, Menu, Nav, Theme

### Community 18 - "Scheduler"
Cohesion: 0.13
Nodes (5): Scheduler, Task, Sequence, Scheduler.Task, Step

### Community 21 - "Codec"
Cohesion: 0.15
Nodes (3): Codec, Codec<>, FileStore

### Community 23 - ".events"
Cohesion: 0.16
Nodes (3): Prompt, Pending, Stdlib

### Community 24 - "DatabaseType"
Cohesion: 0.11
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 25 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 27 - "MinestomScheduler"
Cohesion: 0.17
Nodes (4): Boards, Shown, MinestomScheduler, Task

### Community 28 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 31 - "net.minestom.server.entity.Player"
Cohesion: 0.18
Nodes (3): Players, Snapshot, Teleports

### Community 38 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 40 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 41 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 54 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 287 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **30 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `net.minestom.server.instance.Instance`, `Cuboid`, `Builder`, `Override`, `Builder`, `Team`, `Regions.java`, `Datapack.java`, `Region`, `.orient`, `.lerp`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.056265984654731455 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `Format`, `Database`, `ColumnType`, `Query`, `Json.java`, `MongoRepository.java`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.053763440860215055 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `Redis`, `MongoRepository`, `ColumnType`, `map`, `Codec`, `Override`, `MongoRepository.java`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `net.kyori.adventure.audience.Audience` be split into smaller, more focused modules?**
  _Cohesion score 0.061367621274108705 - nodes in this community are weakly interconnected._
