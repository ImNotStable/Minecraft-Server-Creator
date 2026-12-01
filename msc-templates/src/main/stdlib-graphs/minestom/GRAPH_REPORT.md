
## Corpus Check
- 74 files · ~35,297 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1347 nodes · 2956 edges · 58 communities (23 shown, 35 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 193 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- net.kyori.adventure.audience.Audience
- MongoRepository
- Codec
- MinestomScheduler
- ColumnType
- net.minestom.server.coordinate.Point
- Datapack
- Cache
- Format
- Vec3
- Repository
- Database
- Gui
- Scheduler
- Hologram
- Area
- Team
- Query
- java.util.random.RandomGenerator
- LootTable
- ItemBuilder
- Json.java
- net.minestom.server.item.ItemStack
- Override
- Game
- Dialogue
- Row
- Listener
- net.kyori.adventure.text.Component
- EventBus
- DatabaseConfig
- Builder
- Cuboid
- java.sql.Connection
- Refreshers
- .end
- net.minestom.server.entity.Player
- Leaderboard
- Snapshot
- Schem
- Randoms
- Builder
- .apply
- net.minestom.server.coordinate.Pos
- RateLimiter
- Phase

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

## Communities (58 total, 35 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Permissions, Group, GroupEdit, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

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
Cohesion: 0.08
Nodes (7): Boards, Shown, MinestomScheduler, Task, Prompt, Pending, Stdlib

### Community 6 - "ColumnType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 7 - "net.minestom.server.coordinate.Point"
Cohesion: 0.09
Nodes (4): Locations, ParticleEffect, Structures, Schem

### Community 8 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 12 - "Repository"
Cohesion: 0.14
Nodes (4): Repository, Field, Economy, Account

### Community 14 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 15 - "Gui"
Cohesion: 0.12
Nodes (6): GuiLayout, Gui, GuiClick, Menu, Nav, Theme

### Community 16 - "Scheduler"
Cohesion: 0.13
Nodes (5): Scheduler, Task, Sequence, Scheduler.Task, Step

### Community 22 - "java.util.random.RandomGenerator"
Cohesion: 0.13
Nodes (4): Region, Region, Region, WeightedRandom

### Community 23 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 27 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 29 - "Dialogue"
Cohesion: 0.22
Nodes (4): Dialogue, Builder, Choice, Page

### Community 37 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 41 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 43 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 57 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 292 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **35 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `Regions.java`, `Builder`, `Cuboid`, `net.minestom.server.coordinate.Point`, `.orient`, `Area`, `Team`, `java.util.random.RandomGenerator`, `list`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05750658472344162 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `Codec`, `ColumnType`, `map`, `Override`, `MongoRepository.java`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05257936507936508 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `Regions.java`, `Builder`, `.end`, `Scheduler`, `Builder`, `Team`, `Phase`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Should `net.kyori.adventure.audience.Audience` be split into smaller, more focused modules?**
  _Cohesion score 0.06328320802005012 - nodes in this community are weakly interconnected._
