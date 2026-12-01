
## Corpus Check
- 74 files · ~35,348 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1316 nodes · 2910 edges · 60 communities (22 shown, 38 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 188 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository
- net.kyori.adventure.audience.Audience
- Codec
- MinestomScheduler
- net.minestom.server.coordinate.Point
- DatabaseType
- Datapack
- Format
- Cache
- Vec3
- Scheduler
- Gui
- Dialogue
- Database
- Query
- Area
- Hologram
- Redis.java
- Override
- LootTable
- ItemBuilder
- net.minestom.server.item.ItemStack
- Game
- Team
- list
- Repository
- Row
- Region
- DatabaseConfig
- java.sql.Connection
- net.minestom.server.entity.Player
- .update
- Arena
- Cuboid
- Players.java
- net.kyori.adventure.text.Component
- EventBus
- .end
- Leaderboard
- Schem
- Listener
- Builder
- net.minestom.server.coordinate.Pos
- Randoms
- Refreshers
- .apply
- Phase
- RateLimiter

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
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java

## Import Cycles
- None detected.

## Communities (60 total, 38 thin omitted)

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

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 5 - "MinestomScheduler"
Cohesion: 0.08
Nodes (7): Boards, Shown, MinestomScheduler, Task, Pending, Prompt, Stdlib

### Community 6 - "net.minestom.server.coordinate.Point"
Cohesion: 0.09
Nodes (4): Locations, ParticleEffect, Schem, Structures

### Community 7 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 8 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 9 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 10 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 12 - "Scheduler"
Cohesion: 0.11
Nodes (5): Scheduler, Task, Sequence, Scheduler.Task, Step

### Community 13 - "Gui"
Cohesion: 0.12
Nodes (6): GuiLayout, Gui, GuiClick, Menu, Nav, Theme

### Community 14 - "Dialogue"
Cohesion: 0.17
Nodes (5): Builder, Choice, Dialogue, Page, Npcs

### Community 16 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 23 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 24 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 35 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 37 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 44 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 45 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 57 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 284 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **38 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Region`, `net.minestom.server.coordinate.Point`, `Arena`, `Cuboid`, `Datapack.java`, `.join`, `.orient`, `net.minestom.server.coordinate.Pos`, `.lerp`, `Team`, `Gui.java`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.06247086247086247 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `.update`, `DatabaseType`, `Format`, `Database`, `Query`, `Redis.java`, `MongoRepository.java`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05902980713033314 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `Codec`, `MinestomScheduler`, `DatabaseType`, `map`, `Redis.java`, `Override`, `MongoRepository.java`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
