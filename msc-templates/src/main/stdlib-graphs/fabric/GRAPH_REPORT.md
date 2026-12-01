
## Corpus Check
- 79 files · ~38,080 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1431 nodes · 3204 edges · 65 communities (24 shown, 41 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Scheduler
- Bar
- MongoRepository
- DatabaseType
- Datapack
- net.minecraft.server.level.ServerPlayer
- Format
- Dialogue
- Cache
- Vec3
- net.minecraft.world.item.ItemStack
- Gui
- Redis
- ItemBuilder.java
- Database
- Hologram
- java.util.random.RandomGenerator
- Redis.java
- Query
- Codec
- Override
- LootTable
- Repository
- .scheduler
- net.minecraft.network.chat.Component
- Row
- Task
- Hooks
- java.sql.Connection
- Listener
- Players.java
- net.minecraft.world.entity.player.Player
- Arena
- Game
- Cuboid
- .update
- .end
- Team
- Bar
- Messages
- EventBus
- Leaderboard
- DatabaseConfig
- Nametags.java
- Builder
- Refreshers
- Randoms
- Sidebar
- .phase
- RateLimiter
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
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Hooks.java → src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/TickScheduler.java

## Import Cycles
- None detected.

## Communities (65 total, 41 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Scheduler"
Cohesion: 0.05
Nodes (7): ParticleEffect, Structures, Scheduler, Sequence, Step, BlockEntity, Schem

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 6 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 8 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Dialogue"
Cohesion: 0.11
Nodes (6): Locations, Npcs, Builder, Choice, Dialogue, Page

### Community 10 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 12 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.12
Nodes (3): CustomItems, Definition, ItemBuilder

### Community 13 - "Gui"
Cohesion: 0.11
Nodes (4): Gui, Menu, Theme, GuiLayout

### Community 14 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 17 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 19 - "java.util.random.RandomGenerator"
Cohesion: 0.12
Nodes (4): Region, Region, Region, WeightedRandom

### Community 23 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 24 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 25 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 30 - ".scheduler"
Cohesion: 0.13
Nodes (3): Pending, Prompt, Stdlib

### Community 33 - "Task"
Cohesion: 0.22
Nodes (3): Entry, TickScheduler, Task

### Community 36 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 45 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 50 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 61 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 317 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Scheduler`, `Listener`, `net.minecraft.server.level.ServerPlayer`, `Arena`, `Dialogue`, `Cuboid`, `map`, `.orient`, `Hologram`, `.addScore`, `java.util.random.RandomGenerator`, `Npcs.java`, `Regions.java`, `.warmup`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Task`, `Scheduler`, `Listener`, `Arena`, `.end`, `Team`, `.addScore`, `Builder`, `Regions.java`, `.phase`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `DatabaseType`, `Format`, `.update`, `Database`, `Redis.java`, `Query`, `MongoRepository.java`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.054098360655737705 - nodes in this community are weakly interconnected._
