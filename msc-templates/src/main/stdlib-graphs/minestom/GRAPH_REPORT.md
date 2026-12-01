
## Corpus Check
- 71 files · ~32,325 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1246 nodes · 2751 edges · 53 communities (21 shown, 32 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 180 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- MongoRepository.java
- Scheduler
- net.minestom.server.instance.Instance
- CommandTree
- net.kyori.adventure.audience.Audience
- Dialogue
- Redis
- Datapack
- Cache
- Vec3
- Repository
- Database
- Json.java
- DatabaseType
- ColumnType
- Query
- list
- Codec
- Override
- LootTable
- Gui.java
- net.minestom.server.item.ItemStack
- Game
- Team
- Row
- ItemBuilder
- Format
- Text.java
- Arena
- Cuboid
- CommandTree.java
- EventBus
- .end
- Leaderboard
- net.minestom.server.entity.Player
- Nametags.java
- .events
- Override
- Listener
- Builder
- Randoms
- Schema
- Migration
- Phase
- RateLimiter

## Hub nodes (most connected - your core abstractions)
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
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Stdlib` --references--> `MinestomScheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Stdlib.java → src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java
- `Field` --references--> `ColumnType`  [EXTRACTED]
  src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/Repository.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/ColumnType.java

## Import Cycles
- None detected.

## Communities (53 total, 32 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "MongoRepository.java"
Cohesion: 0.06
Nodes (6): Id, Indexed, Length, Mongo, Store<>, MongoRepository

### Community 2 - "Scheduler"
Cohesion: 0.05
Nodes (12): Scheduler, Task, Sequence, Scheduler.Task, Step, Boards, Shown, MinestomScheduler (+4 more)

### Community 3 - "net.minestom.server.instance.Instance"
Cohesion: 0.06
Nodes (7): Region, Locations, ParticleEffect, Area, Regions, Schem, Structures

### Community 4 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 5 - "net.kyori.adventure.audience.Audience"
Cohesion: 0.07
Nodes (5): Messages, Bar, Feedback, Sounds, Lang

### Community 6 - "Dialogue"
Cohesion: 0.08
Nodes (6): Builder, Choice, Dialogue, Page, Hologram, Npcs

### Community 7 - "Redis"
Cohesion: 0.08
Nodes (8): Messenger, Messenger, Subscription, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 8 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 11 - "Repository"
Cohesion: 0.14
Nodes (4): Field, Repository, Account, Economy

### Community 12 - "Database"
Cohesion: 0.11
Nodes (5): Database, DatabaseException, PoolStats, RowMapper, SqlFunction

### Community 15 - "DatabaseType"
Cohesion: 0.09
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 16 - "ColumnType"
Cohesion: 0.14
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 20 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 21 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 22 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 23 - "Gui.java"
Cohesion: 0.20
Nodes (4): Gui, GuiClick, Menu, Nav

### Community 36 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 37 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 51 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 270 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **32 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Arena`, `Cuboid`, `.orient`, `net.minestom.server.instance.Instance`, `Dialogue`, `Override`, `.join`, `list`, `Team`, `Regions.java`?**
  _High betweenness centrality (0.120) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.061018437225636525 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `MongoRepository.java`, `Database`, `Json.java`, `Repository.java`, `ColumnType`, `Query`, `Row`?**
  _High betweenness centrality (0.115) - this node is a cross-community bridge._
- **Should `MongoRepository.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06093189964157706 - nodes in this community are weakly interconnected._
- **Why does `Scheduler` connect `Scheduler` to `Arena`, `net.minestom.server.instance.Instance`, `net.kyori.adventure.audience.Audience`, `uuid`, `Repository.java`, `Builder`, `map`, `list`, `Game`, `Regions.java`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.05478750640040963 - nodes in this community are weakly interconnected._
