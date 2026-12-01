
## Corpus Check
- 79 files · ~37,799 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1420 nodes · 3186 edges · 72 communities (21 shown, 51 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Bar
- MongoRepository
- Datapack
- DatabaseType
- Dialogue
- Format
- Cache
- Vec3
- net.minecraft.server.level.ServerPlayer
- Redis
- Hooks
- Hologram
- net.minecraft.network.chat.Component
- Database
- TickScheduler
- Query
- ItemBuilder
- Gui
- Redis.java
- Codec
- Override
- LootTable
- list
- Repository
- Row
- Region
- Structures.java
- net.minecraft.world.entity.player.Player
- Listener
- Gui.java
- DatabaseConfig
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- Scheduler
- Players.java
- .update
- Arena
- Game
- Cuboid
- .end
- Team
- Schem
- Messages
- EventBus
- Leaderboard
- net.minecraft.world.item.ItemStack
- Nametags.java
- Sequence
- Refreshers
- Sidebar
- .left
- Builder
- Randoms
- .apply
- .phase
- RateLimiter
- Locations.java
- .warmup
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 98 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Gui` - 39 edges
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

## Communities (72 total, 51 thin omitted)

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

### Community 4 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 5 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 6 - "Dialogue"
Cohesion: 0.12
Nodes (5): Npcs, Builder, Choice, Dialogue, Page

### Community 7 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 12 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 13 - "Hooks"
Cohesion: 0.13
Nodes (3): CustomItems, Hooks, Stdlib

### Community 16 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 20 - "Gui"
Cohesion: 0.15
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 24 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 25 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 31 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 38 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 46 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 51 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 66 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 310 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **51 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `Hologram.java`, `Locations.java`, `Dialogue`, `net.minecraft.server.level.ServerLevel`, `.warmup`, `map`, `net.minecraft.server.level.ServerPlayer`, `Arena`, `Cuboid`, `Hologram`, `.orient`, `.addScore`, `Regions.java`, `Region`?**
  _High betweenness centrality (0.116) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `DatabaseType`, `Format`, `.update`, `Database`, `Query`, `Redis.java`, `uuid`, `Row`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05789235639981909 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `.phase`, `Scheduler`, `Arena`, `.end`, `Team`, `.addScore`, `Regions.java`, `Builder`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.06009783368273934 - nodes in this community are weakly interconnected._
