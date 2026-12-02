
## Corpus Check
- 80 files · ~38,927 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1439 nodes · 3231 edges · 75 communities (21 shown, 54 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Bar
- DatabaseType
- Datapack
- Hologram
- Format
- Cache
- Vec3
- TickScheduler
- net.minecraft.world.item.ItemStack
- Database
- Gui
- Dialogue
- Redis.java
- Query
- list
- ItemBuilder.java
- MongoRepository
- Codec
- Override
- LootTable
- Mongo
- Repository
- Stdlib.java
- Sidebar.java
- net.minecraft.server.level.ServerLevel
- Row
- Region
- Structures.java
- java.sql.Connection
- Hooks
- Listener
- net.minecraft.network.chat.Component
- Area
- net.minecraft.server.level.ServerPlayer
- net.minecraft.world.entity.player.Player
- Arena
- Game
- Cuboid
- Override
- Players.java
- .update
- .end
- Team
- Schem
- Regions
- Redis
- EventBus
- Messenger
- Scheduler
- Messages
- Leaderboard
- DatabaseConfig
- Refreshers
- net.minecraft.world.entity.Entity
- Nametags.java
- Sequence
- Builder
- Randoms
- .phase
- RateLimiter
- Prompt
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

## Communities (75 total, 54 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "Bar"
Cohesion: 0.05
Nodes (5): Text, Bar, Feedback, Sounds, Bar

### Community 3 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 4 - "Datapack"
Cohesion: 0.08
Nodes (4): Config, Validated, Datapack, Recipes

### Community 5 - "Hologram"
Cohesion: 0.09
Nodes (3): ChunkHolds, Chunk, Hologram

### Community 7 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 13 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 14 - "Gui"
Cohesion: 0.13
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 15 - "Dialogue"
Cohesion: 0.17
Nodes (5): Builder, Choice, Dialogue, Page, Npcs

### Community 21 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 22 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 23 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 32 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 34 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 44 - "Override"
Cohesion: 0.22
Nodes (3): JedisPubSub, Messenger, Store<>

### Community 47 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 52 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 54 - "Messenger"
Cohesion: 0.23
Nodes (3): Messenger, Messenger, Subscription

### Community 67 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 316 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **54 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Region`, `Listener`, `.lerp`, `Gui.java`, `Hologram`, `Area`, `Arena`, `map`, `Cuboid`, `.warmup`, `Regions`, `.addScore`, `net.minecraft.server.level.ServerLevel`, `net.minecraft.world.entity.Entity`, `.orient`?**
  _High betweenness centrality (0.122) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `DatabaseType`, `Format`, `Database`, `.update`, `Redis.java`, `Query`, `MongoRepository.java`, `Row`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Builder`, `.phase`, `Listener`, `Gui.java`, `Arena`, `.end`, `Team`, `.addScore`, `Scheduler`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.05 - nodes in this community are weakly interconnected._
