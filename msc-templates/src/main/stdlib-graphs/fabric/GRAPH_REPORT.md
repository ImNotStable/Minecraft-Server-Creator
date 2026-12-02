
## Corpus Check
- 80 files · ~38,900 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1439 nodes · 3229 edges · 62 communities (23 shown, 39 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Regions.java
- net.minecraft.server.level.ServerPlayer
- Permissions
- CommandTree
- Bar
- MongoRepository
- DatabaseType
- Datapack
- Hologram
- Cache
- Format
- Vec3
- Gui
- Structures.java
- Redis
- Database
- Redis.java
- Query
- Team
- TickScheduler
- net.minecraft.network.chat.Component
- Codec
- LootTable
- list
- net.minecraft.server.level.ServerLevel
- net.minecraft.world.entity.player.Player
- Override
- Repository
- Game
- Row
- Region
- Listener
- java.sql.Connection
- Cuboid
- Messages
- .update
- Arena
- .end
- EventBus
- Scheduler
- Leaderboard
- Bar
- DatabaseConfig
- Nametags.java
- fabric/Sounds.java
- Sequence
- Sidebar
- .left
- Builder
- Randoms
- Phase
- RateLimiter
- Refreshers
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

## Communities (62 total, 39 thin omitted)

### Community 0 - "Regions.java"
Cohesion: 0.05
Nodes (5): Hooks, Area, Position, Regions, Stdlib

### Community 1 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.05
Nodes (11): CustomItems, Definition, Feedback, Locations, Npcs, Players, Snapshot, Builder (+3 more)

### Community 2 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 3 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 4 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 5 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 6 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 7 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 8 - "Hologram"
Cohesion: 0.09
Nodes (3): Chunk, Hologram, ChunkHolds

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 12 - "Gui"
Cohesion: 0.11
Nodes (4): Gui, Nav, Theme, GuiLayout

### Community 13 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, BlockEntity, Schem

### Community 14 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 17 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 25 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 30 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 35 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 37 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 43 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 44 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 58 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 316 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **39 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Regions.java`, `net.minecraft.server.level.ServerPlayer`, `Region`, `Listener`, `Cuboid`, `.orient`, `Hologram`, `Arena`, `uuid`, `map`, `Datapack.java`, `Team`, `net.minecraft.server.level.ServerLevel`?**
  _High betweenness centrality (0.121) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Regions.java` be split into smaller, more focused modules?**
  _Cohesion score 0.05098934550989345 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `DatabaseType`, `.update`, `Format`, `uuid`, `Database`, `Redis.java`, `Query`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `net.minecraft.server.level.ServerPlayer` be split into smaller, more focused modules?**
  _Cohesion score 0.0532724505327245 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `Arena`, `.end`, `Scheduler`, `uuid`, `Team`, `Builder`, `Phase`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
