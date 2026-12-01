
## Corpus Check
- 78 files · ~36,149 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1412 nodes · 3134 edges · 67 communities (22 shown, 45 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- CommandTree
- Permissions
- MongoRepository
- Bar
- Codec
- net.minecraft.network.chat.Component
- Cache
- Stdlib.java
- Format
- Datapack
- Vec3
- Repository
- Gui
- Database
- ColumnType
- Cuboid
- Redis.java
- java.util.random.RandomGenerator
- net.minecraft.server.level.ServerPlayer
- Query
- Dialogue
- DatabaseType
- LootTable
- Scheduler
- Override
- TickScheduler
- net.minecraft.world.item.ItemStack
- Bar
- Row
- Game
- Listener
- Hologram
- EventBus
- Messages
- ParticleEffect
- Team
- java.sql.Connection
- Menu
- .end
- Players.java
- Leaderboard
- Schem
- Hooks
- Nametags.java
- Randoms
- Sequence
- Builder
- .left
- neoforge/Sounds.java
- Sidebar
- Locations
- Config
- Migration
- RateLimiter
- Phase
- Scheduler.Task
- .warmup

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 99 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Gui` - 39 edges
6. `Permissions` - 32 edges
7. `Datapack` - 31 edges
8. `CommandTree` - 29 edges
9. `Shapes` - 29 edges
10. `Scheduler` - 29 edges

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

## Communities (67 total, 45 thin omitted)

### Community 0 - "CommandTree"
Cohesion: 0.05
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 1 - "Permissions"
Cohesion: 0.05
Nodes (7): Store, WriteBehind, Permissions, Group, GroupEdit, User, PlayerData

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 6 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 11 - "Repository"
Cohesion: 0.14
Nodes (4): Repository, Field, Economy, Account

### Community 12 - "Gui"
Cohesion: 0.10
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 13 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 14 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 15 - "Cuboid"
Cohesion: 0.10
Nodes (3): Arena, Builder, Cuboid

### Community 18 - "java.util.random.RandomGenerator"
Cohesion: 0.11
Nodes (4): Region, Region, Region, WeightedRandom

### Community 21 - "Dialogue"
Cohesion: 0.19
Nodes (5): Dialogue, Builder, Choice, Page, Npcs

### Community 23 - "DatabaseType"
Cohesion: 0.11
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 24 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 25 - "Scheduler"
Cohesion: 0.17
Nodes (4): Scheduler, Task, Refreshers, Job

### Community 26 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 37 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 41 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 43 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 64 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 301 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **45 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Database` connect `Database` to `Permissions`, `Format`, `java.sql.Connection`, `Repository`, `ColumnType`, `Repository.java`, `DatabaseType`, `map`, `Migration`?**
  _High betweenness centrality (0.115) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.051643192488262914 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Phase`, `Listener`, `Team`, `.end`, `Cuboid`, `.addScore`, `Builder`, `Scheduler`, `Gui.java`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.0528169014084507 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `.warmup`, `Listener`, `Hologram`, `Stdlib.java`, `ParticleEffect`, `.orient`, `Cuboid`, `linkedhashmap`, `.addScore`, `java.util.random.RandomGenerator`, `net.minecraft.server.level.ServerPlayer`, `Scheduler`, `map`, `Locations`, `Gui.java`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06262626262626263 - nodes in this community are weakly interconnected._
