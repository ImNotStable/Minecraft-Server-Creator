
## Corpus Check
- 80 files · ~39,100 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1482 nodes · 3328 edges · 70 communities (24 shown, 46 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 216 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Regions
- Scheduler
- Bar
- Datapack
- ColumnType
- Cache
- Format
- Repository
- net.minecraft.network.chat.Component
- Hologram
- net.minecraft.server.level.ServerPlayer
- Database
- Gui
- Vec3
- Structures.java
- Team
- Redis.java
- Permissions
- list
- Codec
- Query
- Cmd.java
- LootTable
- MongoRepository
- java.sql.Connection
- Override
- Dialogue
- Mongo
- Store
- net.minecraft.world.item.ItemStack
- Row
- Region
- net.minecraft.server.level.ServerLevel
- EventBus
- Players.java
- PlayerData
- Builder
- Game
- .start
- Cuboid
- Override
- Messages
- Redis
- GroupEdit
- .end
- Messenger
- Menu
- Leaderboard
- Nametags.java
- CommandTree
- Ctx
- Listener
- Sidebar
- Randoms
- .dispatch
- neoforge/Sounds.java
- Builder
- Cooldowns
- Refreshers
- Migration
- CommandTree.Source
- RateLimiter
- Locations

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 103 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Gui` - 40 edges
5. `Repository` - 40 edges
6. `Permissions` - 32 edges
7. `Datapack` - 31 edges
8. `Scheduler` - 30 edges
9. `CommandTree` - 29 edges
10. `Shapes` - 29 edges

## Surprising Connections (you probably didn't know these)
- `Cmd` --references--> `CommandTree`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/cmd/CommandTree.java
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

## Communities (70 total, 46 thin omitted)

### Community 0 - "Regions"
Cohesion: 0.06
Nodes (5): Hooks, Regions, Area, Position, Stdlib

### Community 1 - "Scheduler"
Cohesion: 0.05
Nodes (11): Scheduler, Task, Sequence, Scheduler.Task, Step, Bar, Prompt, Pending (+3 more)

### Community 2 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 3 - "Datapack"
Cohesion: 0.08
Nodes (4): Config, Validated, Datapack, Recipes

### Community 4 - "ColumnType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 5 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 7 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 8 - "Repository"
Cohesion: 0.12
Nodes (4): Repository, Field, Economy, Account

### Community 10 - "Hologram"
Cohesion: 0.11
Nodes (3): ChunkHolds, Hologram, Chunk

### Community 11 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.11
Nodes (3): Definition, Feedback, Npcs

### Community 12 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, DatabaseConfig

### Community 14 - "Gui"
Cohesion: 0.11
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 16 - "Structures.java"
Cohesion: 0.11
Nodes (3): Schem, BlockEntity, Structures

### Community 21 - "Codec"
Cohesion: 0.15
Nodes (3): Codec, Codec<>, FileStore

### Community 25 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 27 - "java.sql.Connection"
Cohesion: 0.17
Nodes (4): DatabaseException, RowMapper, SqlFunction, Schema

### Community 29 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 30 - "Dialogue"
Cohesion: 0.22
Nodes (4): Dialogue, Builder, Choice, Page

### Community 36 - "Region"
Cohesion: 0.16
Nodes (3): Region, Region, Region

### Community 38 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 43 - ".start"
Cohesion: 0.16
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

### Community 45 - "Override"
Cohesion: 0.22
Nodes (3): JedisPubSub, Messenger, Store<>

### Community 49 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 50 - "Messenger"
Cohesion: 0.21
Nodes (3): Messenger, Messenger, Subscription

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 322 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **46 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Regions`, `Scheduler`, `Region`, `Locations`, `Regions.java`, `net.minecraft.server.level.ServerLevel`, `Builder`, `Hologram`, `net.minecraft.server.level.ServerPlayer`, `Cuboid`, `Team`, `Listener`, `map`, `.lerp`, `.orient`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Regions` be split into smaller, more focused modules?**
  _Cohesion score 0.05754527162977867 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Scheduler`, `Regions.java`, `Builder`, `.start`, `.end`, `Team`, `Listener`, `Builder`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.05115089514066496 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `ColumnType`, `Format`, `Database`, `MongoRepository.java`, `Redis.java`, `Query`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
