
## Corpus Check
- 70 files · ~32,024 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1233 nodes · 2721 edges · 57 communities (22 shown, 35 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 180 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository
- net.minestom.server.instance.Instance
- net.kyori.adventure.audience.Audience
- DatabaseType
- Datapack
- Format
- Cache
- Vec3
- Redis
- Scheduler
- Team
- Redis.java
- Database
- Query
- Text.java
- Gui.java
- Listener
- Codec
- Override
- Game
- LootTable
- Dialogue
- Hologram
- net.minestom.server.item.ItemStack
- ItemBuilder
- list
- net.minestom.server.entity.Player
- Repository
- Row
- Region
- DatabaseConfig
- MinestomScheduler
- java.sql.Connection
- .update
- Cuboid
- .end
- EventBus
- Arena
- Leaderboard
- .scheduler
- .events
- Builder
- Randoms
- .apply
- Locations.java
- .show
- RateLimiter

## God Nodes (most connected - your core abstractions)
1. `Vec3` - 85 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 33 edges
6. `Shapes` - 29 edges
7. `Datapack` - 28 edges
8. `Scheduler` - 27 edges
9. `Store` - 26 edges
10. `Cache` - 22 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Boards.java → src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `MinestomScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Stdlib` --references--> `MinestomScheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Stdlib.java → src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java

## Import Cycles
- None detected.

## Communities (57 total, 35 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "net.minestom.server.instance.Instance"
Cohesion: 0.07
Nodes (5): ParticleEffect, Area, Regions, Schem, Structures

### Community 4 - "net.kyori.adventure.audience.Audience"
Cohesion: 0.08
Nodes (5): Messages, Bar, Feedback, Sounds, Lang

### Community 5 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 6 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 7 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 11 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 12 - "Scheduler"
Cohesion: 0.12
Nodes (5): Scheduler, Task, Sequence, Scheduler.Task, Step

### Community 15 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 18 - "Gui.java"
Cohesion: 0.17
Nodes (4): Gui, GuiClick, Menu, Nav

### Community 19 - "Listener"
Cohesion: 0.15
Nodes (6): Listener, Phase, ENDING, RUNNING, STARTING, WAITING

### Community 20 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 21 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 23 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 24 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 34 - "Region"
Cohesion: 0.17
Nodes (3): Region, Region, Region

### Community 39 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 42 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 43 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 268 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **35 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Repository` connect `Repository` to `Row`, `DatabaseType`, `Format`, `.update`, `Redis.java`, `Database`, `Query`, `MongoRepository.java`?**
  _High betweenness centrality (0.125) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.06293706293706294 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Region`, `net.minestom.server.instance.Instance`, `map`, `Cuboid`, `Regions.java`, `Arena`, `Team`, `.orient`, `Listener`, `Locations.java`, `.lerp`?**
  _High betweenness centrality (0.120) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05499735589635114 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Repository`, `Permissions`, `DatabaseType`, `DatabaseConfig`, `java.sql.Connection`, `.update`, `Format`, `Regions.java`, `Database.java`, `.apply`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
