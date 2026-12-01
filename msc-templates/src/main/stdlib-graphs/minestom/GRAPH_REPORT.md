
## Corpus Check
- 74 files · ~35,395 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1317 nodes · 2912 edges · 59 communities (25 shown, 34 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 188 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository
- net.kyori.adventure.audience.Audience
- MinestomScheduler
- Datapack
- Cache
- LootTable
- Repository
- Vec3
- Gui
- Hologram
- Redis
- Database
- Scheduler
- Team
- ColumnType
- java.util.random.RandomGenerator
- Format
- DatabaseType
- Query
- Area
- Structures.java
- ItemBuilder
- Codec
- Override
- Dialogue
- Json.java
- net.minestom.server.coordinate.Point
- net.minestom.server.item.ItemStack
- Listener
- net.minestom.server.entity.Player
- Row
- Game
- Cuboid
- java.sql.Connection
- net.kyori.adventure.text.Component
- Arena
- .end
- EventBus
- Leaderboard
- Nametags.java
- Id.java
- Refreshers
- Builder
- Randoms
- Migration
- Phase
- RateLimiter
- .warmup

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 85 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Gui` - 34 edges
6. `Permissions` - 33 edges
7. `Shapes` - 29 edges
8. `Scheduler` - 29 edges
9. `Datapack` - 28 edges
10. `Store` - 26 edges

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

## Communities (59 total, 34 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "net.kyori.adventure.audience.Audience"
Cohesion: 0.07
Nodes (5): Messages, Bar, Feedback, Sounds, Lang

### Community 4 - "MinestomScheduler"
Cohesion: 0.08
Nodes (7): Boards, Shown, MinestomScheduler, Task, Pending, Prompt, Stdlib

### Community 5 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 6 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 7 - "LootTable"
Cohesion: 0.11
Nodes (9): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder, BlockEntity (+1 more)

### Community 8 - "Repository"
Cohesion: 0.14
Nodes (4): Field, Repository, Account, Economy

### Community 10 - "Gui"
Cohesion: 0.11
Nodes (6): GuiLayout, Gui, GuiClick, Menu, Nav, Theme

### Community 13 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 14 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 15 - "Scheduler"
Cohesion: 0.12
Nodes (5): Scheduler, Task, Sequence, Scheduler.Task, Step

### Community 17 - "ColumnType"
Cohesion: 0.14
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 18 - "java.util.random.RandomGenerator"
Cohesion: 0.11
Nodes (4): Region, Region, Region, WeightedRandom

### Community 20 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 24 - "Structures.java"
Cohesion: 0.12
Nodes (3): Locations, Schem, Structures

### Community 26 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 27 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 28 - "Dialogue"
Cohesion: 0.22
Nodes (4): Builder, Choice, Dialogue, Page

### Community 42 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 45 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 46 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 50 - "Id.java"
Cohesion: 0.47
Nodes (3): Id, Indexed, Length

### Community 56 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 285 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **34 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `net.minestom.server.coordinate.Point`, `Listener`, `Cuboid`, `Arena`, `.orient`, `Team`, `java.util.random.RandomGenerator`, `Structures.java`, `Regions.java`, `list`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.06247086247086247 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `Gui.java`, `Database`, `ColumnType`, `Repository.java`, `Query`, `Json.java`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05902980713033314 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `MongoRepository.java`, `MinestomScheduler`, `map`, `Redis`, `ColumnType`, `Codec`, `Override`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
