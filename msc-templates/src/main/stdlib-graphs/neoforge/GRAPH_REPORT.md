
## Corpus Check
- 79 files · ~37,333 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1412 nodes · 3158 edges · 70 communities (22 shown, 48 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 203 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Cache
- Bar
- MongoRepository
- DatabaseType
- Datapack
- ItemBuilder
- Dialogue
- Vec3
- Gui
- net.minecraft.server.level.ServerPlayer
- Redis
- Hologram
- Database
- Query
- Team
- net.minecraft.network.chat.Component
- Format
- Repository.java
- Scheduler
- Area
- Codec
- LootTable
- net.minecraft.server.level.ServerLevel
- MongoRepository.java
- Task
- list
- Repository
- Game
- Stdlib.java
- Row
- Listener
- Region
- Structures.java
- java.sql.Connection
- Messages
- Cuboid
- Gui.java
- .update
- Arena
- .end
- Schem
- net.minecraft.world.entity.player.Player
- EventBus
- Leaderboard
- DatabaseConfig
- Hooks
- Nametags.java
- Builder
- Randoms
- Sidebar
- Phase
- RateLimiter
- Prompt
- Refreshers
- CustomItems
- Locations.java
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 98 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Gui` - 38 edges
6. `Permissions` - 33 edges
7. `Datapack` - 30 edges
8. `Scheduler` - 30 edges
9. `Shapes` - 29 edges
10. `CommandTree` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Bar` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Hooks.java → src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/TickScheduler.java

## Import Cycles
- None detected.

## Communities (70 total, 48 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "Cache"
Cohesion: 0.06
Nodes (13): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+5 more)

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 6 - "Datapack"
Cohesion: 0.08
Nodes (4): Config, Validated, Datapack, Recipes

### Community 8 - "Dialogue"
Cohesion: 0.12
Nodes (5): Builder, Choice, Dialogue, Page, Npcs

### Community 10 - "Gui"
Cohesion: 0.13
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 12 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.13
Nodes (3): Definition, Players, Snapshot

### Community 13 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 15 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 22 - "Scheduler"
Cohesion: 0.15
Nodes (3): Scheduler, Sequence, Step

### Community 24 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 25 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 27 - "MongoRepository.java"
Cohesion: 0.19
Nodes (3): Id, Indexed, Length

### Community 28 - "Task"
Cohesion: 0.20
Nodes (3): Task, Entry, TickScheduler

### Community 35 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 37 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 44 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 48 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 60 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 311 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `Region`, `Locations.java`, `Cuboid`, `Dialogue`, `Arena`, `map`, `Hologram`, `.init`, `Datapack.java`, `Team`, `Area`, `Game.java`, `.orient`, `net.minecraft.server.level.ServerLevel`, `.lerp`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `DatabaseType`, `java.sql.Connection`, `.update`, `map`, `DatabaseConfig`, `Database.java`, `MongoRepository.java`, `Repository`?**
  _High betweenness centrality (0.115) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06009615384615385 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `DatabaseType`, `.update`, `Database`, `Query`, `Repository.java`, `MongoRepository.java`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Should `Cache` be split into smaller, more focused modules?**
  _Cohesion score 0.06127946127946128 - nodes in this community are weakly interconnected._
