
## Corpus Check
- 75 files · ~36,276 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1326 nodes · 2942 edges · 61 communities (24 shown, 37 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 192 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- MongoRepository
- CommandTree
- .mm
- MinestomScheduler
- net.minestom.server.coordinate.Point
- DatabaseType
- Datapack
- Format
- Cache
- Gui
- Vec3
- Redis
- Scheduler
- Area
- Regions.java
- Redis.java
- Database
- ItemBuilder
- Query
- Hologram
- list
- Text.java
- Codec
- LootTable
- Override
- Game
- Team
- net.minestom.server.item.ItemStack
- Dialogue
- Repository
- Row
- Region
- DatabaseConfig
- java.sql.Connection
- .update
- Arena
- Cuboid
- Players.java
- Refreshers
- EventBus
- .end
- Leaderboard
- Schem
- Nametags.java
- Listener
- net.minestom.server.entity.Player
- Builder
- Randoms
- net.minestom.server.coordinate.Pos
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
7. `Scheduler` - 30 edges
8. `Shapes` - 29 edges
9. `Datapack` - 28 edges
10. `Store` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `MinestomScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Regions` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Regions.java → src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (61 total, 37 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (8): Store, WriteBehind, Group, GroupEdit, Permissions, User, Cmd, PlayerData

### Community 1 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 2 - "CommandTree"
Cohesion: 0.07
Nodes (6): CommandTree, Ctx, Fail, Source, Cooldowns, CommandTree.Source

### Community 3 - ".mm"
Cohesion: 0.08
Nodes (5): Messages, Bar, Feedback, Sounds, Lang

### Community 4 - "MinestomScheduler"
Cohesion: 0.08
Nodes (7): Boards, Shown, MinestomScheduler, Task, Pending, Prompt, Stdlib

### Community 5 - "net.minestom.server.coordinate.Point"
Cohesion: 0.09
Nodes (4): Locations, ParticleEffect, Schem, Structures

### Community 6 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 7 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 8 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "Gui"
Cohesion: 0.12
Nodes (6): GuiLayout, Gui, GuiClick, Menu, Nav, Theme

### Community 13 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 14 - "Scheduler"
Cohesion: 0.12
Nodes (5): Scheduler, Task, Sequence, Scheduler.Task, Step

### Community 15 - "Area"
Cohesion: 0.14
Nodes (3): Area, Presence, Regions

### Community 18 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 26 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 27 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 28 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 32 - "Dialogue"
Cohesion: 0.22
Nodes (4): Builder, Choice, Dialogue, Page

### Community 35 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 37 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 43 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 44 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 58 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 288 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **37 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Region`, `net.minestom.server.coordinate.Point`, `Arena`, `Cuboid`, `Regions.java`, `.join`, `.orient`, `list`, `.lerp`, `Team`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05261261261261261 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `MinestomScheduler`, `DatabaseType`, `map`, `Redis`, `Redis.java`, `MongoRepository.java`, `Codec`, `Override`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `.update`, `DatabaseType`, `Format`, `Redis.java`, `Database`, `Query`, `Repository.java`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06901960784313725 - nodes in this community are weakly interconnected._
