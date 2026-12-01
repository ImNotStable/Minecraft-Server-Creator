
## Corpus Check
- 80 files · ~38,921 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1438 nodes · 3225 edges · 64 communities (24 shown, 40 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Scheduler
- MongoRepository
- Bar
- Datapack
- DatabaseType
- Hologram
- Format
- Cache
- ItemBuilder
- Gui
- Vec3
- Dialogue
- Structures.java
- Redis
- net.minecraft.server.level.ServerPlayer
- list
- Database
- .init
- Query
- Team
- Codec
- Override
- LootTable
- Game
- Json.java
- .phase
- Region
- net.minecraft.network.chat.Component
- Repository
- Row
- Area
- DatabaseConfig
- Messages
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- Players.java
- .update
- Cuboid
- Regions
- net.minecraft.world.entity.player.Player
- Arena
- .end
- EventBus
- Leaderboard
- Refreshers
- Nametags.java
- Listener
- neoforge/Sounds.java
- Sidebar
- Builder
- Randoms
- .apply
- RateLimiter
- Locations.java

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

## Communities (64 total, 40 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "Scheduler"
Cohesion: 0.06
Nodes (10): Scheduler, Task, Sequence, Scheduler.Task, Step, Pending, Prompt, Teleports (+2 more)

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 5 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 6 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 7 - "Hologram"
Cohesion: 0.09
Nodes (3): ChunkHolds, Chunk, Hologram

### Community 8 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 11 - "Gui"
Cohesion: 0.12
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 13 - "Dialogue"
Cohesion: 0.14
Nodes (5): Builder, Choice, Dialogue, Page, Npcs

### Community 14 - "Structures.java"
Cohesion: 0.11
Nodes (3): BlockEntity, Schem, Structures

### Community 16 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 18 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.13
Nodes (3): CustomItems, Definition, Feedback

### Community 20 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 26 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 27 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 28 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 32 - ".phase"
Cohesion: 0.14
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

### Community 33 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 42 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 49 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 51 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 316 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Region`, `Scheduler`, `Area`, `Hologram`, `net.minecraft.server.level.ServerLevel`, `Cuboid`, `Regions`, `linkedhashmap`, `Arena`, `Gui.java`, `.orient`, `Dialogue`, `Listener`, `Team`, `Locations.java`?**
  _High betweenness centrality (0.112) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.058385093167701865 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `DatabaseType`, `Format`, `.update`, `Database`, `Query`, `Json.java`, `Repository.java`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06009615384615385 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `.phase`, `Scheduler`, `Arena`, `Gui.java`, `.end`, `Listener`, `Team`, `Builder`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.06363636363636363 - nodes in this community are weakly interconnected._
