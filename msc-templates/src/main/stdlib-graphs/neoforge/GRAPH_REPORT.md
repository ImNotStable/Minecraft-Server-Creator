
## Corpus Check
- 79 files · ~37,537 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1417 nodes · 3170 edges · 69 communities (23 shown, 46 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 203 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Area
- MongoRepository
- Datapack
- Database
- ItemBuilder
- Cache
- DatabaseType
- Vec3
- Gui
- list
- Structures.java
- Redis
- Dialogue
- Hologram
- Repository.java
- net.minecraft.network.chat.Component
- net.minecraft.server.level.ServerPlayer
- Query
- Team
- Repository
- Codec
- Override
- LootTable
- Bar
- Game
- Region
- Json.java
- TickScheduler
- java.sql.Connection
- Row
- Listener
- .update
- Format
- Gui.java
- Messages
- Text.java
- net.minecraft.server.level.ServerLevel
- Players.java
- Cuboid
- net.kyori.adventure.audience.Audience
- Arena
- .end
- Refreshers
- EventBus
- Scheduler
- Leaderboard
- net.minecraft.world.entity.player.Player
- Bar
- Economy.java
- Nametags.java
- .scheduler
- Builder
- Sequence
- Randoms
- ui/Sounds.java
- .apply
- Phase
- RateLimiter
- Teleports.java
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

## Communities (69 total, 46 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "Area"
Cohesion: 0.06
Nodes (4): Hooks, Area, Regions, Stdlib

### Community 3 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 5 - "Database"
Cohesion: 0.09
Nodes (4): Database, PoolStats, RowMapper, DatabaseConfig

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 10 - "Gui"
Cohesion: 0.12
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 13 - "Structures.java"
Cohesion: 0.11
Nodes (3): BlockEntity, Schem, Structures

### Community 14 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 15 - "Dialogue"
Cohesion: 0.15
Nodes (5): Builder, Choice, Dialogue, Page, Npcs

### Community 18 - "net.minecraft.network.chat.Component"
Cohesion: 0.12
Nodes (3): Feedback, Sidebar, State

### Community 19 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.14
Nodes (3): CustomItems, Definition, Locations

### Community 24 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 25 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 29 - "Region"
Cohesion: 0.14
Nodes (3): Region, Region, Region

### Community 32 - "java.sql.Connection"
Cohesion: 0.20
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 46 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 48 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 54 - "Economy.java"
Cohesion: 0.42
Nodes (3): Id, Indexed, Length

### Community 65 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 312 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **46 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `Area`, `Teleports.java`, `net.minecraft.server.level.ServerLevel`, `Cuboid`, `Datapack.java`, `list`, `Arena`, `Npcs.java`, `Dialogue`, `Hologram`, `.orient`, `net.minecraft.server.level.ServerPlayer`, `Team`, `map`, `Region`?**
  _High betweenness centrality (0.112) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.058385093167701865 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Phase`, `Listener`, `list`, `Arena`, `.end`, `Scheduler`, `Team`, `Builder`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06009615384615385 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `java.sql.Connection`, `.apply`, `Permissions`, `.update`, `DatabaseType`, `list`, `Repository`, `Database.java`, `Economy.java`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `Area` be split into smaller, more focused modules?**
  _Cohesion score 0.05704365079365079 - nodes in this community are weakly interconnected._
