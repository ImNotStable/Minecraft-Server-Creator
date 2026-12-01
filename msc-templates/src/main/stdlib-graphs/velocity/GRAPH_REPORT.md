
## Corpus Check
- 61 files · ~29,248 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1105 nodes · 2327 edges · 54 communities (20 shown, 34 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 168 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository.java
- Redis
- Datapack
- Cache
- Scheduler
- Vec3
- VelocityScheduler
- Database
- ColumnType
- Redis.java
- Format
- Query
- DatabaseType
- Codec
- LootTable
- Override
- Text.java
- Team
- Bar
- Game
- Listener
- Repository
- Row
- Dialogue
- Messages
- EventBus
- Region
- .update
- Cuboid
- java.sql.Connection
- Builder
- net.kyori.adventure.audience.Audience
- .end
- Leaderboard
- Schem
- Randoms
- Builder
- Sounds.java
- Migration
- GuiLayout.java
- RateLimiter
- Phase
- Reason
- WeightedRandom

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 76 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Datapack` - 29 edges
6. `Shapes` - 29 edges
7. `Permissions` - 29 edges
8. `Store` - 27 edges
9. `CommandTree` - 25 edges
10. `Scheduler` - 24 edges

## Surprising Connections (you probably didn't know these)
- `VelocityScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-velocity/io/github/imnotstable/msc/stdlib/velocity/VelocityScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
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

## Communities (54 total, 34 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Permissions, Group, GroupEdit, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (8): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, SimpleCommand, CommandTree.Source

### Community 2 - "MongoRepository.java"
Cohesion: 0.06
Nodes (6): Id, Indexed, Length, Mongo, Store<>, MongoRepository

### Community 3 - "Redis"
Cohesion: 0.08
Nodes (8): Messenger, Messenger, Subscription, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 4 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 5 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 6 - "Scheduler"
Cohesion: 0.09
Nodes (7): Scheduler, Task, Sequence, Scheduler.Task, Step, Refreshers, Job

### Community 8 - "VelocityScheduler"
Cohesion: 0.11
Nodes (4): Servers, Stdlib, VelocityScheduler, Task

### Community 10 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 11 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 16 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 17 - "Codec"
Cohesion: 0.16
Nodes (3): Codec, Codec<>, FileStore

### Community 18 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 19 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 28 - "Dialogue"
Cohesion: 0.24
Nodes (4): Dialogue, Builder, Choice, Page

### Community 30 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 31 - "Region"
Cohesion: 0.17
Nodes (3): Region, Region, Region

### Community 35 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 50 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

### Community 51 - "Reason"
Cohesion: 0.40
Nodes (5): Reason, LAST_STANDING, SCORE, STOPPED, TIME

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 234 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **34 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `Builder`, `Scheduler`, `.end`, `Vec3`, `list`, `Builder`, `Phase`, `Reason`, `Team`, `Listener`?**
  _High betweenness centrality (0.124) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.06013986013986014 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `.update`, `MongoRepository.java`, `Database`, `ColumnType`, `Redis.java`, `Query`, `Repository.java`, `Row`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05649717514124294 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `.update`, `MongoRepository.java`, `java.sql.Connection`, `list`, `ColumnType`, `Migration`, `Database.java`, `DatabaseType`, `Repository`?**
  _High betweenness centrality (0.093) - this node is a cross-community bridge._
- **Should `MongoRepository.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06312098188194039 - nodes in this community are weakly interconnected._
