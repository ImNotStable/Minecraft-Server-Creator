
## Corpus Check
- 74 files · ~35,495 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1320 nodes · 2921 edges · 55 communities (23 shown, 32 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 188 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- Area
- .mm
- Dialogue
- MongoRepository
- CommandTree
- MinestomScheduler
- DatabaseType
- Datapack
- Scheduler
- Format
- Cache
- Vec3
- Gui
- Redis
- Database
- Redis.java
- Query
- list
- Codec
- Override
- LootTable
- ItemBuilder
- Game
- Team
- net.minestom.server.entity.Player
- Repository
- net.minestom.server.item.ItemStack
- Row
- Region
- java.sql.Connection
- Arena
- Cuboid
- .update
- net.kyori.adventure.text.Component
- EventBus
- .end
- Leaderboard
- Schem
- Nametags.java
- DatabaseConfig
- Listener
- Builder
- Randoms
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

## Communities (55 total, 32 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "Area"
Cohesion: 0.06
Nodes (6): Locations, ParticleEffect, Area, Regions, Schem, Structures

### Community 2 - ".mm"
Cohesion: 0.06
Nodes (6): Messages, Bar, Feedback, Sounds, CommandTree.Source, Lang

### Community 3 - "Dialogue"
Cohesion: 0.07
Nodes (7): Builder, Choice, Dialogue, Page, Hologram, Npcs, Teleports

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "CommandTree"
Cohesion: 0.07
Nodes (6): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd

### Community 6 - "MinestomScheduler"
Cohesion: 0.08
Nodes (7): Boards, Shown, MinestomScheduler, Task, Pending, Prompt, Stdlib

### Community 7 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 8 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 9 - "Scheduler"
Cohesion: 0.09
Nodes (7): Scheduler, Task, Sequence, Scheduler.Task, Step, Job, Refreshers

### Community 10 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 11 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 14 - "Gui"
Cohesion: 0.11
Nodes (6): GuiLayout, Gui, GuiClick, Menu, Nav, Theme

### Community 15 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 17 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 22 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 23 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 24 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 34 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 35 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 40 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 41 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 52 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 287 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **32 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Store` connect `Permissions` to `MongoRepository`, `MinestomScheduler`, `DatabaseType`, `MongoRepository.java`, `Redis`, `Redis.java`, `Codec`, `Override`, `map`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.06247086247086247 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Area`, `Region`, `Arena`, `Cuboid`, `.join`, `Gui.java`, `.orient`, `list`, `.lerp`, `Team`?**
  _High betweenness centrality (0.097) - this node is a cross-community bridge._
- **Should `Area` be split into smaller, more focused modules?**
  _Cohesion score 0.05704365079365079 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `.update`, `DatabaseType`, `Format`, `MongoRepository.java`, `Database`, `Redis.java`, `Query`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Should `.mm` be split into smaller, more focused modules?**
  _Cohesion score 0.060451977401129946 - nodes in this community are weakly interconnected._
