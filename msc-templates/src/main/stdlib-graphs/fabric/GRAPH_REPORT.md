
## Corpus Check
- 80 files · ~38,886 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1438 nodes · 3223 edges · 77 communities (23 shown, 54 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Regions.java
- Permissions
- CommandTree
- Bar
- Datapack
- DatabaseType
- Cache
- Format
- Vec3
- Hologram
- Structures.java
- Gui
- Database
- Query
- list
- MongoRepository
- Codec
- LootTable
- Dialogue
- Override
- Mongo
- net.minecraft.server.level.ServerPlayer
- Json.java
- Repository
- Row
- Npcs
- Region
- TickScheduler
- net.minecraft.world.item.ItemStack
- Listener
- DatabaseConfig
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- net.minecraft.world.entity.player.Player
- ItemBuilder
- .update
- Arena
- Game
- Cuboid
- Override
- Players
- .scheduler
- .end
- Team
- Redis
- Messages
- EventBus
- Messenger
- Scheduler
- Leaderboard
- Bar
- Nametags.java
- fabric/Sounds.java
- Sidebar
- Builder
- Sequence
- Randoms
- Refreshers
- .apply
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

## Communities (77 total, 54 thin omitted)

### Community 0 - "Regions.java"
Cohesion: 0.05
Nodes (4): Hooks, Area, Regions, Stdlib

### Community 1 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 2 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 5 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 6 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 7 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Hologram"
Cohesion: 0.11
Nodes (3): Chunk, Hologram, ChunkHolds

### Community 10 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, BlockEntity, Schem

### Community 11 - "Gui"
Cohesion: 0.13
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 14 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 18 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 19 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 20 - "Dialogue"
Cohesion: 0.22
Nodes (4): Builder, Choice, Dialogue, Page

### Community 21 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 30 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 37 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 44 - "Override"
Cohesion: 0.22
Nodes (3): JedisPubSub, Messenger, Store<>

### Community 47 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 51 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 53 - "Messenger"
Cohesion: 0.23
Nodes (3): Messenger, Messenger, Subscription

### Community 70 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 316 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **54 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Regions.java`, `Listener`, `net.minecraft.server.level.ServerLevel`, `Hologram`, `Arena`, `.warmup`, `Cuboid`, `linkedhashmap`, `.lerp`, `.orient`, `.addScore`, `Gui.java`, `Npcs`, `Region`, `uuid`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Regions.java` be split into smaller, more focused modules?**
  _Cohesion score 0.05086071987480438 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Builder`, `Listener`, `.phase`, `Arena`, `.end`, `Team`, `.addScore`, `Scheduler`, `uuid`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `DatabaseType`, `Format`, `.update`, `Database`, `Query`, `Json.java`, `MongoRepository.java`, `Row`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06009615384615385 - nodes in this community are weakly interconnected._
