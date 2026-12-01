
## Corpus Check
- 79 files · ~37,841 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1423 nodes · 3188 edges · 72 communities (21 shown, 51 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Area
- Bar
- MongoRepository
- ItemBuilder
- Datapack
- DatabaseType
- Cache
- Gui
- Vec3
- Redis
- Datapack.java
- Hologram
- TickScheduler
- Redis.java
- Database
- Query
- Dialogue
- Codec
- Override
- LootTable
- list
- Region
- duration
- net.minecraft.server.level.ServerPlayer
- Repository
- Row
- Structures.java
- Format
- Listener
- Cuboid
- DatabaseConfig
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- Players.java
- net.minecraft.world.entity.Entity
- .update
- Arena
- Game
- net.minecraft.world.entity.player.Player
- .end
- Team
- Messages
- EventBus
- Leaderboard
- net.minecraft.network.chat.Component
- Scheduler
- Schem
- Refreshers
- Id.java
- Nametags.java
- Sequence
- Sidebar
- Builder
- Randoms
- .apply
- .phase
- RateLimiter
- Prompt
- Locations.java
- Scheduler.Task
- .warmup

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

## Communities (72 total, 51 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "Area"
Cohesion: 0.06
Nodes (4): Hooks, Area, Regions, Stdlib

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 6 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 7 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 9 - "Gui"
Cohesion: 0.12
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 12 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 17 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 19 - "Dialogue"
Cohesion: 0.18
Nodes (5): Builder, Choice, Dialogue, Page, Npcs

### Community 20 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 21 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 22 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 25 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 36 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 44 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 47 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 55 - "Id.java"
Cohesion: 0.47
Nodes (3): Id, Indexed, Length

### Community 65 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 313 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **51 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `Cuboid`, `Area`, `net.minecraft.server.level.ServerLevel`, `.lerp`, `Locations.java`, `net.minecraft.world.entity.Entity`, `.warmup`, `Arena`, `map`, `Hologram`, `.addScore`, `Npcs.java`, `Gui.java`, `Region`, `.orient`?**
  _High betweenness centrality (0.116) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.058385093167701865 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `.update`, `DatabaseType`, `Repository.java`, `Redis.java`, `Database`, `Query`, `list`, `Row`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `.phase`, `Arena`, `.end`, `Team`, `.addScore`, `Scheduler`, `Gui.java`, `Builder`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `Area` be split into smaller, more focused modules?**
  _Cohesion score 0.05576923076923077 - nodes in this community are weakly interconnected._
