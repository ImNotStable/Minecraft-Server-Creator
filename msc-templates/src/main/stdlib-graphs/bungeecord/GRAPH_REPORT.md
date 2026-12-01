
## Corpus Check
- 62 files · ~29,547 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1125 nodes · 2381 edges · 52 communities (19 shown, 33 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 170 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository
- Codec
- BungeeScheduler
- Cache
- Format
- Vec3
- Scheduler
- Database
- Datapack
- ColumnType
- Json.java
- java.util.random.RandomGenerator
- DatabaseType
- Query
- Team
- LootTable
- Game
- Override
- Bar
- .end
- Listener
- Repository
- Row
- Dialogue
- net.kyori.adventure.audience.Audience
- .update
- EventBus
- Cuboid
- Text.java
- Messages
- java.sql.Connection
- net.md_5.bungee.api.CommandSender
- Builder
- Leaderboard
- Schem
- Randoms
- Builder
- Sounds.java
- Config
- Migration
- GuiLayout.java
- RateLimiter
- Phase

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 76 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Datapack` - 29 edges
6. `Shapes` - 29 edges
7. `Permissions` - 29 edges
8. `CommandTree` - 28 edges
9. `Store` - 27 edges
10. `Scheduler` - 24 edges

## Surprising Connections (you probably didn't know these)
- `BungeeScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-bungeecord/io/github/imnotstable/msc/stdlib/bungeecord/BungeeScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Field` --references--> `ColumnType`  [EXTRACTED]
  src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/Repository.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/ColumnType.java
- `Database` --references--> `DatabaseConfig`  [EXTRACTED]
  src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/Database.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/DatabaseConfig.java
- `Repository` --references--> `Database`  [EXTRACTED]
  src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/Repository.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/Database.java
- `Economy` --references--> `Database`  [EXTRACTED]
  src/msc-stdlib/io/github/imnotstable/msc/stdlib/economy/Economy.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/Database.java

## Import Cycles
- None detected.

## Communities (52 total, 33 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (8): PlayerData, Events, Store, WriteBehind, Permissions, Group, GroupEdit, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (8): Cmd, CommandTree.Source, TreeCommand, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 4 - "BungeeScheduler"
Cohesion: 0.11
Nodes (4): BungeeScheduler, Task, Servers, Stdlib

### Community 5 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 6 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 8 - "Scheduler"
Cohesion: 0.10
Nodes (7): Scheduler, Task, Sequence, Scheduler.Task, Step, Refreshers, Job

### Community 9 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 11 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 15 - "java.util.random.RandomGenerator"
Cohesion: 0.13
Nodes (4): Region, Region, Region, WeightedRandom

### Community 16 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 19 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 21 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 25 - ".end"
Cohesion: 0.17
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 29 - "Dialogue"
Cohesion: 0.24
Nodes (4): Dialogue, Builder, Choice, Page

### Community 32 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 37 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 51 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 235 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **33 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Repository` connect `Repository` to `Format`, `Database`, `ColumnType`, `Repository.java`, `Json.java`, `Query`, `Row`, `.update`?**
  _High betweenness centrality (0.119) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05432595573440644 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Builder`, `Scheduler`, `Repository.java`, `Builder`, `Team`, `Phase`, `.end`, `Listener`?**
  _High betweenness centrality (0.112) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05654761904761905 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `Codec`, `ColumnType`, `MongoRepository.java`, `Override`, `map`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06262626262626263 - nodes in this community are weakly interconnected._
