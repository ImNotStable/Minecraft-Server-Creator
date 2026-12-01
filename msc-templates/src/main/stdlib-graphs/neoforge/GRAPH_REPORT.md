
## Corpus Check
- 79 files · ~37,630 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1418 nodes · 3175 edges · 73 communities (20 shown, 53 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 204 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- MongoRepository
- Structures.java
- DatabaseType
- Datapack
- Cache
- Vec3
- Redis
- Format
- Gui
- Hologram
- Database
- Area
- Query
- Team
- list
- net.minecraft.server.level.ServerPlayer
- Redis.java
- Codec
- Override
- LootTable
- .scheduler
- Hooks
- Dialogue
- Repository
- Game
- duration
- ItemBuilder
- TickScheduler
- net.minecraft.world.item.ItemStack
- Sidebar.java
- Row
- Listener
- Region
- java.sql.Connection
- Players.java
- net.minecraft.world.entity.player.Player
- Cuboid
- .update
- Arena
- .end
- Bar
- net.kyori.adventure.audience.Audience
- EventBus
- Scheduler
- Messages
- Leaderboard
- net.minecraft.network.chat.Component
- DatabaseConfig
- neoforge/Feedback.java
- .mm
- Nametags.java
- neoforge/Sounds.java
- Sequence
- Builder
- Refreshers
- Randoms
- ui/Sounds.java
- Phase
- RateLimiter
- Locations.java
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

## Communities (73 total, 53 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "Structures.java"
Cohesion: 0.06
Nodes (5): BlockEntity, Schem, ParticleEffect, Structures, Teleports

### Community 4 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 5 - "Datapack"
Cohesion: 0.08
Nodes (4): Config, Validated, Datapack, Recipes

### Community 6 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 9 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 10 - "Format"
Cohesion: 0.11
Nodes (4): Id, Indexed, Length, Format

### Community 11 - "Gui"
Cohesion: 0.13
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 13 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 21 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 22 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 23 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 27 - "Dialogue"
Cohesion: 0.22
Nodes (4): Builder, Choice, Dialogue, Page

### Community 38 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 40 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 46 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 50 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 67 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 311 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **53 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Structures.java`, `Listener`, `.lerp`, `Region`, `Locations.java`, `Cuboid`, `Hologram`, `Arena`, `Area`, `Team`, `list`, `net.minecraft.server.level.ServerPlayer`, `map`, `.orient`, `Gui.java`?**
  _High betweenness centrality (0.115) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.058385093167701865 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `DatabaseType`, `MongoRepository.java`, `java.sql.Connection`, `Format`, `.update`, `DatabaseConfig`, `Gui.java`, `Repository`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `DatabaseType`, `MongoRepository.java`, `Format`, `.update`, `Database`, `Query`, `Redis.java`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
