
## Corpus Check
- 80 files · ~38,990 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1480 nodes · 3326 edges · 67 communities (22 shown, 45 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 216 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Regions
- Permissions
- CommandTree
- Bar
- MongoRepository
- Codec
- ColumnType
- Hologram
- Cache
- Format
- Repository
- Datapack
- MongoRepository.java
- net.minecraft.network.chat.Component
- Vec3
- Dialogue
- Database
- Gui
- Structures.java
- list
- Query
- net.minecraft.server.level.ServerPlayer
- TickScheduler
- LootTable
- java.sql.Connection
- Override
- net.minecraft.world.item.ItemStack
- Region
- Row
- Game
- Listener
- net.minecraft.server.level.ServerLevel
- EventBus
- Bar
- Messages
- Builder
- Team
- Cuboid
- Players
- .end
- Menu
- Scheduler
- Leaderboard
- Nametags.java
- Randoms
- forge/Sounds.java
- Sequence
- Builder
- Refreshers
- Sidebar
- Config
- Migration
- Locations
- Prompt
- RateLimiter
- Phase
- .warmup
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 103 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Gui` - 40 edges
5. `Repository` - 40 edges
6. `Permissions` - 32 edges
7. `Datapack` - 31 edges
8. `Scheduler` - 30 edges
9. `CommandTree` - 29 edges
10. `Shapes` - 29 edges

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

## Communities (67 total, 45 thin omitted)

### Community 0 - "Regions"
Cohesion: 0.06
Nodes (5): Hooks, Regions, Area, Position, Stdlib

### Community 1 - "Permissions"
Cohesion: 0.05
Nodes (7): PlayerData, Store, WriteBehind, Permissions, Group, GroupEdit, User

### Community 2 - "CommandTree"
Cohesion: 0.05
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 6 - "ColumnType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 7 - "Hologram"
Cohesion: 0.09
Nodes (3): Hologram, Chunk, ChunkHolds

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 9 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 10 - "Repository"
Cohesion: 0.12
Nodes (4): Repository, Field, Economy, Account

### Community 15 - "Dialogue"
Cohesion: 0.13
Nodes (5): Npcs, Dialogue, Builder, Choice, Page

### Community 16 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, DatabaseConfig

### Community 17 - "Gui"
Cohesion: 0.11
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 18 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, Schem, BlockEntity

### Community 24 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 25 - "java.sql.Connection"
Cohesion: 0.17
Nodes (4): DatabaseException, RowMapper, SqlFunction, Schema

### Community 26 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 30 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 36 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 43 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 64 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 320 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **45 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Regions`, `.warmup`, `Listener`, `net.minecraft.server.level.ServerLevel`, `Hologram`, `Builder`, `Cuboid`, `.orient`, `Dialogue`, `list`, `map`, `.addScore`, `Locations`, `Region`?**
  _High betweenness centrality (0.119) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Regions` be split into smaller, more focused modules?**
  _Cohesion score 0.05516475379489078 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Phase`, `Listener`, `Builder`, `Team`, `.end`, `Scheduler`, `.addScore`, `map`, `Builder`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.053208137715179966 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `ColumnType`, `Format`, `MongoRepository.java`, `Gui.java`, `Database`, `Query`, `Row`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.054244306418219465 - nodes in this community are weakly interconnected._
