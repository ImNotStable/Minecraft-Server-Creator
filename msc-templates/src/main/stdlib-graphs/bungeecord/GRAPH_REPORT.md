
## Corpus Check
- 63 files · ~29,932 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1100 nodes · 2349 edges · 54 communities (20 shown, 34 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 167 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository
- DatabaseType
- Datapack
- BungeeScheduler
- Format
- Scheduler
- Cache
- Vec3
- Redis
- Database
- Query
- list
- Codec
- Override
- LootTable
- Text.java
- Game
- Team
- Json.java
- Dialogue
- Bar
- Repository
- Row
- Region
- DatabaseConfig
- java.sql.Connection
- .update
- Arena
- Cuboid
- Messages
- EventBus
- .end
- Leaderboard
- Schem
- net.kyori.adventure.audience.Audience
- Listener
- BungeeText.java
- Builder
- Randoms
- Sounds.java
- .apply
- Refreshers.java
- Phase
- RateLimiter

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 75 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 30 edges
6. `Shapes` - 29 edges
7. `Datapack` - 28 edges
8. `Store` - 26 edges
9. `CommandTree` - 25 edges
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

## Communities (54 total, 34 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (8): Events, PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (8): Cmd, CommandTree.Source, TreeCommand, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 4 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 5 - "BungeeScheduler"
Cohesion: 0.11
Nodes (4): BungeeScheduler, Task, Servers, Stdlib

### Community 6 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 7 - "Scheduler"
Cohesion: 0.09
Nodes (7): Scheduler, Task, Sequence, Scheduler.Task, Step, Job, Refreshers

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 13 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 16 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 17 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 18 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 25 - "Dialogue"
Cohesion: 0.22
Nodes (4): Builder, Choice, Dialogue, Page

### Community 29 - "Region"
Cohesion: 0.17
Nodes (3): Region, Region, Region

### Community 31 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 36 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 37 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 52 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 229 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **34 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `Arena`, `.end`, `Scheduler`, `Listener`, `Repository.java`, `.join`, `Builder`, `Phase`, `Team`?**
  _High betweenness centrality (0.128) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.0579476861167002 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `.update`, `DatabaseType`, `Format`, `Repository.java`, `Database`, `Query`, `Json.java`, `Row`?**
  _High betweenness centrality (0.121) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06271186440677966 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Arena`, `Cuboid`, `Repository.java`, `Datapack.java`, `.join`, `.lerp`, `.orient`, `Team`, `Region`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.0660377358490566 - nodes in this community are weakly interconnected._
