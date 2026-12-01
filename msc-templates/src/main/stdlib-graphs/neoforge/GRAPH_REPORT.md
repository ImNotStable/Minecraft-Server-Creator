
## Corpus Check
- 79 files · ~38,496 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1431 nodes · 3206 edges · 67 communities (20 shown, 47 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Gui
- Bar
- MongoRepository
- Codec
- DatabaseType
- Datapack
- Format
- Cache
- Vec3
- Database
- java.util.random.RandomGenerator
- Hologram
- Dialogue
- Query
- Repository.java
- ItemBuilder
- ItemBuilder.java
- Override
- LootTable
- net.minecraft.server.level.ServerPlayer
- Area
- Repository
- net.minecraft.world.item.ItemStack
- Stdlib.java
- Sidebar.java
- Row
- Structures.java
- java.sql.Connection
- Listener
- Cuboid
- .scheduler
- net.minecraft.network.chat.Component
- net.minecraft.server.level.ServerLevel
- TickScheduler
- Players.java
- Arena
- Game
- .update
- .end
- Team
- Schem
- Hooks
- EventBus
- Scheduler
- Messages
- Leaderboard
- DatabaseConfig
- Nametags.java
- Sequence
- Builder
- Randoms
- .phase
- RateLimiter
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
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Hooks.java → src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/TickScheduler.java
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java

## Import Cycles
- None detected.

## Communities (67 total, 47 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "Gui"
Cohesion: 0.06
Nodes (8): GuiLayout, Job, Refreshers, Gui, GuiClick, Menu, Nav, Theme

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 6 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 7 - "Datapack"
Cohesion: 0.08
Nodes (4): Config, Validated, Datapack, Recipes

### Community 8 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 12 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 13 - "java.util.random.RandomGenerator"
Cohesion: 0.11
Nodes (4): Region, Region, Region, WeightedRandom

### Community 16 - "Dialogue"
Cohesion: 0.17
Nodes (5): Builder, Choice, Dialogue, Page, Npcs

### Community 22 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 23 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 28 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.20
Nodes (3): CustomItems, Definition, Locations

### Community 33 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 46 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 50 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 63 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 317 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **47 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `Cuboid`, `.warmup`, `net.minecraft.network.chat.Component`, `net.minecraft.server.level.ServerLevel`, `.init`, `Arena`, `map`, `java.util.random.RandomGenerator`, `Gui.java`, `Hologram`, `.addScore`, `.orient`, `Npcs.java`, `net.minecraft.world.item.ItemStack`, `Area`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `Arena`, `.end`, `Gui.java`, `Team`, `.addScore`, `Scheduler`, `Builder`, `.phase`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `DatabaseType`, `Format`, `Database`, `.update`, `Query`, `Repository.java`, `Row`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `Gui` be split into smaller, more focused modules?**
  _Cohesion score 0.06265664160401002 - nodes in this community are weakly interconnected._
