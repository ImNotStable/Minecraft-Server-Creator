
## Corpus Check
- 74 files · ~33,567 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1318 nodes · 2930 edges · 59 communities (23 shown, 36 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 192 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository
- Scheduler
- Bar
- DatabaseType
- Datapack
- net.minecraft.world.item.ItemStack
- Format
- Cache
- Vec3
- Redis
- Team
- ItemBuilder
- net.minecraft.server.level.ServerPlayer
- Database
- Hooks
- Area
- Redis.java
- Query
- net.minecraft.network.chat.Component
- Dialogue
- Codec
- Override
- LootTable
- Repository
- list
- Row
- Hologram
- java.sql.Connection
- Cuboid
- Region
- net.minecraft.server.level.ServerLevel
- Game
- Players.java
- .update
- Arena
- .end
- Messages
- EventBus
- Leaderboard
- DatabaseConfig
- Listener
- Sidebar
- Builder
- fabric/Sounds.java
- Randoms
- .phase
- RateLimiter

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 96 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 33 edges
6. `Datapack` - 30 edges
7. `Shapes` - 29 edges
8. `Scheduler` - 27 edges
9. `Gui` - 26 edges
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
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (59 total, 36 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "Scheduler"
Cohesion: 0.07
Nodes (10): Pending, Prompt, Teleports, Entry, TickScheduler, Scheduler, Task, Sequence (+2 more)

### Community 4 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 5 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 6 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 7 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.11
Nodes (5): Gui, GuiClick, Menu, Nav, Theme

### Community 8 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 11 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 15 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.14
Nodes (3): CustomItems, Definition, Npcs

### Community 16 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 18 - "Area"
Cohesion: 0.15
Nodes (3): Locations, Area, Regions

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

### Community 33 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 35 - "Region"
Cohesion: 0.17
Nodes (3): Region, Region, Region

### Community 42 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 44 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 56 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 285 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Hologram`, `Cuboid`, `Scheduler`, `Region`, `net.minecraft.server.level.ServerLevel`, `Arena`, `Team`, `net.minecraft.server.level.ServerPlayer`, `Listener`, `Area`, `map`, `.orient`, `.lerp`, `uuid`?**
  _High betweenness centrality (0.144) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.058385093167701865 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `DatabaseType`, `Redis`, `map`, `Redis.java`, `Codec`, `Override`, `MongoRepository.java`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06057692307692308 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Scheduler`, `Arena`, `.end`, `Team`, `Listener`, `.start`, `Builder`, `.phase`, `uuid`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
