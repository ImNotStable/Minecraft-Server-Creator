
## Corpus Check
- 79 files · ~37,530 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1417 nodes · 3169 edges · 61 communities (22 shown, 39 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 204 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Bar
- Cache
- MongoRepository
- DatabaseType
- Datapack
- Gui
- ItemBuilder
- Vec3
- Structures.java
- Area
- Redis
- Redis.java
- Format
- Team
- Hologram
- Database
- TickScheduler
- duration
- Dialogue
- Query
- net.minecraft.world.item.ItemStack
- Scheduler
- net.minecraft.server.level.ServerPlayer
- net.minecraft.server.level.ServerLevel
- Codec
- LootTable
- Hooks
- Listener
- list
- Repository
- Game
- Sidebar.java
- Row
- Region
- java.sql.Connection
- net.minecraft.network.chat.Component
- Cuboid
- .update
- Arena
- .end
- Messages
- EventBus
- Leaderboard
- DatabaseConfig
- net.minecraft.world.entity.player.Player
- Nametags.java
- fabric/Sounds.java
- .left
- Builder
- Randoms
- RateLimiter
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
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Hooks.java → src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/TickScheduler.java
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java

## Import Cycles
- None detected.

## Communities (61 total, 39 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Bar"
Cohesion: 0.05
Nodes (5): Bar, Text, Bar, Feedback, Sounds

### Community 3 - "Cache"
Cohesion: 0.06
Nodes (13): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+5 more)

### Community 4 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 6 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 7 - "Gui"
Cohesion: 0.09
Nodes (7): Gui, GuiClick, Nav, Theme, GuiLayout, Job, Refreshers

### Community 11 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, BlockEntity, Schem

### Community 13 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 15 - "Format"
Cohesion: 0.11
Nodes (4): Id, Indexed, Length, Format

### Community 18 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 22 - "Dialogue"
Cohesion: 0.17
Nodes (5): Npcs, Builder, Choice, Dialogue, Page

### Community 24 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.15
Nodes (3): CustomItems, Definition, Locations

### Community 25 - "Scheduler"
Cohesion: 0.16
Nodes (4): Scheduler, Task, Sequence, Step

### Community 28 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 29 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 32 - "Listener"
Cohesion: 0.16
Nodes (6): Listener, Phase, ENDING, RUNNING, STARTING, WAITING

### Community 38 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 40 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 45 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 47 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 311 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **39 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `Region`, `Gui.java`, `Cuboid`, `.lerp`, `Area`, `Arena`, `Team`, `Hologram`, `map`, `.orient`, `net.minecraft.world.item.ItemStack`, `net.minecraft.server.level.ServerLevel`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `Gui.java`, `Arena`, `.end`, `Team`, `Builder`, `Scheduler`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `Repository`, `DatabaseType`, `java.sql.Connection`, `Gui.java`, `.update`, `Format`, `DatabaseConfig`, `Database.java`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.05 - nodes in this community are weakly interconnected._
