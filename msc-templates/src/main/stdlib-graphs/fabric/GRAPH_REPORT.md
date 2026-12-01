
## Corpus Check
- 79 files · ~37,417 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1415 nodes · 3161 edges · 68 communities (22 shown, 46 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 203 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Bar
- MongoRepository
- Codec
- Datapack
- DatabaseType
- Cache
- Dialogue
- Vec3
- Area
- list
- Format
- net.minecraft.server.level.ServerPlayer
- Hooks
- duration
- Hologram
- Redis.java
- net.minecraft.world.item.ItemStack
- Database
- Query
- net.minecraft.network.chat.Component
- Scheduler
- Gui
- LootTable
- TickScheduler
- Override
- Repository
- Row
- Region
- Structures.java
- Listener
- DatabaseConfig
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- .update
- Arena
- Game
- Cuboid
- Messages
- .end
- Team
- Schem
- EventBus
- Leaderboard
- net.minecraft.world.entity.player.Player
- Sidebar
- Nametags.java
- Builder
- fabric/Sounds.java
- Refreshers
- Randoms
- GuiLayout
- .apply
- .phase
- Prompt
- RateLimiter
- Locations.java
- .warmup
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
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `GuiLayout`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/GuiLayout.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java

## Import Cycles
- None detected.

## Communities (68 total, 46 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 5 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 6 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "Dialogue"
Cohesion: 0.12
Nodes (5): Npcs, Builder, Choice, Dialogue, Page

### Community 13 - "Format"
Cohesion: 0.11
Nodes (4): Id, Indexed, Length, Format

### Community 14 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.14
Nodes (3): Definition, Players, Snapshot

### Community 15 - "Hooks"
Cohesion: 0.11
Nodes (3): CustomItems, Hooks, Stdlib

### Community 21 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 24 - "Scheduler"
Cohesion: 0.16
Nodes (4): Scheduler, Task, Sequence, Step

### Community 25 - "Gui"
Cohesion: 0.15
Nodes (4): Gui, GuiClick, Nav, Theme

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 28 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 33 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 39 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 46 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 49 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 62 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 312 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **46 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Locations.java`, `.warmup`, `Region`, `Listener`, `net.minecraft.server.level.ServerLevel`, `Dialogue`, `Arena`, `map`, `Area`, `Cuboid`, `.orient`, `Hologram`, `.addScore`, `linkedhashmap`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05879917184265011 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `Arena`, `map`, `.end`, `Team`, `.addScore`, `Builder`, `Scheduler`, `.phase`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05920745920745921 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `DatabaseConfig`, `DatabaseType`, `java.sql.Connection`, `.update`, `map`, `list`, `Format`, `.apply`, `Repository`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.06009783368273934 - nodes in this community are weakly interconnected._
