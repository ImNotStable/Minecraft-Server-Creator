
## Corpus Check
- 79 files · ~37,495 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1414 nodes · 3168 edges · 70 communities (21 shown, 49 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 203 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository.java
- Bar
- DatabaseType
- Datapack
- Redis
- Cache
- Gui
- Vec3
- Structures.java
- Hologram
- Database
- Hooks
- net.minecraft.server.level.ServerPlayer
- Redis.java
- Query
- Team
- Format
- Area
- Dialogue
- Codec
- Override
- LootTable
- list
- ItemBuilder
- Repository
- Game
- net.minecraft.server.level.ServerLevel
- Row
- Region
- Listener
- java.sql.Connection
- TickScheduler
- net.minecraft.network.chat.Component
- Players.java
- Cuboid
- Scheduler
- .update
- Arena
- .end
- Sidebar
- Messages
- EventBus
- Leaderboard
- net.minecraft.world.entity.player.Player
- DatabaseConfig
- Bar
- .scheduler
- Nametags.java
- forge/Sounds.java
- Refreshers
- Sequence
- Builder
- Randoms
- Phase
- RateLimiter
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
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Hooks.java → src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/TickScheduler.java

## Import Cycles
- None detected.

## Communities (70 total, 49 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "MongoRepository.java"
Cohesion: 0.07
Nodes (6): Id, Indexed, Length, Mongo, Store<>, MongoRepository

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 5 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 6 - "Redis"
Cohesion: 0.07
Nodes (8): Messenger, Messenger, Subscription, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "Gui"
Cohesion: 0.11
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 10 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, BlockEntity, Schem

### Community 12 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 14 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.15
Nodes (3): CustomItems, Definition, Npcs

### Community 23 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 24 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 25 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 34 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 36 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 45 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 49 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 64 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 309 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **49 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `net.minecraft.server.level.ServerLevel`, `Locations.java`, `Listener`, `.lerp`, `Region`, `Cuboid`, `Scheduler`, `Hologram`, `Arena`, `Hooks`, `net.minecraft.server.level.ServerPlayer`, `Team`, `Area`, `Gui.java`, `.orient`, `map`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Phase`, `Listener`, `Scheduler`, `Arena`, `.end`, `Team`, `Gui.java`, `Builder`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05789235639981909 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `MongoRepository.java`, `DatabaseType`, `java.sql.Connection`, `.update`, `Database.java`, `Gui.java`, `DatabaseConfig`, `Repository`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `MongoRepository.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06578947368421052 - nodes in this community are weakly interconnected._
