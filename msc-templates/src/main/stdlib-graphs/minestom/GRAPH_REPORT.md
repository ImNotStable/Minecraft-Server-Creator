
## Corpus Check
- 74 files · ~35,091 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1338 nodes · 2938 edges · 58 communities (24 shown, 34 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 193 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- CommandTree
- Permissions
- net.kyori.adventure.audience.Audience
- MongoRepository
- Codec
- MinestomScheduler
- Datapack
- Cache
- Format
- Vec3
- Repository
- Database
- ColumnType
- Team
- Gui
- DatabaseType
- Query
- Structures.java
- Hologram
- Json.java
- Game
- LootTable
- net.minestom.server.item.ItemStack
- list
- net.minestom.server.coordinate.Point
- ItemBuilder
- Override
- Dialogue
- net.minestom.server.instance.Instance
- Row
- Scheduler
- .start
- EventBus
- Refreshers
- Builder
- Cuboid
- Region
- net.minestom.server.entity.Player
- java.sql.Connection
- net.kyori.adventure.text.Component
- Npcs.java
- Leaderboard
- Schem
- Nametags.java
- Listener
- Randoms
- Builder
- Matchmaker
- Migration
- RateLimiter
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 86 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Gui` - 35 edges
6. `Permissions` - 32 edges
7. `Datapack` - 29 edges
8. `Shapes` - 29 edges
9. `Scheduler` - 29 edges
10. `Store` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `MinestomScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (58 total, 34 thin omitted)

### Community 0 - "CommandTree"
Cohesion: 0.05
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 1 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Permissions, Group, GroupEdit, User, PlayerData

### Community 2 - "net.kyori.adventure.audience.Audience"
Cohesion: 0.06
Nodes (5): Messages, Bar, Feedback, Sounds, Lang

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 5 - "MinestomScheduler"
Cohesion: 0.09
Nodes (7): Boards, Shown, MinestomScheduler, Task, Prompt, Pending, Stdlib

### Community 6 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 10 - "Repository"
Cohesion: 0.13
Nodes (4): Repository, Field, Economy, Account

### Community 11 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, RowMapper

### Community 12 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 16 - "Gui"
Cohesion: 0.13
Nodes (6): GuiLayout, Gui, GuiClick, Menu, Nav, Theme

### Community 17 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 20 - "Structures.java"
Cohesion: 0.12
Nodes (3): Locations, Structures, Schem

### Community 23 - "Game"
Cohesion: 0.15
Nodes (8): Game, Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 24 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 29 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 31 - "Dialogue"
Cohesion: 0.23
Nodes (4): Dialogue, Builder, Choice, Page

### Community 36 - "Scheduler"
Cohesion: 0.20
Nodes (3): Scheduler, Sequence, Step

### Community 37 - ".start"
Cohesion: 0.15
Nodes (6): Phase, ENDING, RUNNING, STARTING, WAITING, Task

### Community 38 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 43 - "Region"
Cohesion: 0.18
Nodes (3): Region, Region, Region

### Community 45 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 289 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **34 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Store` connect `Permissions` to `MongoRepository.java`, `MongoRepository`, `Codec`, `ColumnType`, `map`, `Override`, `Gui.java`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05034965034965035 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Builder`, `Cuboid`, `.orient`, `Region`, `Team`, `map`, `Listener`, `Structures.java`, `net.minestom.server.coordinate.Point`, `Gui.java`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05920745920745921 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `MongoRepository.java`, `Row`, `Format`, `Database`, `ColumnType`, `Query`, `Json.java`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `net.kyori.adventure.audience.Audience` be split into smaller, more focused modules?**
  _Cohesion score 0.06390977443609022 - nodes in this community are weakly interconnected._
