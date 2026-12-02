
## Corpus Check
- 80 files · ~39,034 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1440 nodes · 3247 edges · 72 communities (19 shown, 53 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- net.minecraft.server.level.ServerPlayer
- CommandTree
- Bar
- MongoRepository
- DatabaseType
- Datapack
- Hologram
- Gui
- Format
- Cache
- Vec3
- Redis.java
- Redis
- Database
- TickScheduler
- Query
- list
- Repository
- Area
- Permissions
- .init
- Override
- Store
- LootTable
- net.minecraft.server.level.ServerLevel
- net.minecraft.network.chat.Component
- Region
- Row
- Structures.java
- Listener
- Cuboid
- DatabaseConfig
- net.minecraft.world.entity.player.Player
- WriteBehind
- Arena
- Game
- Economy
- .end
- Team
- Messages
- Schem
- EventBus
- GroupEdit
- Scheduler
- Leaderboard
- Bar
- Regions
- FileStore
- Nametags.java
- Refreshers
- neoforge/Sounds.java
- java.sql.Connection
- Sequence
- Sidebar
- Builder
- Randoms
- .phase
- RateLimiter
- Prompt
- Locations.java
- Codec<>
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 100 edges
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

## Communities (72 total, 53 thin omitted)

### Community 0 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.06
Nodes (10): Builder, Choice, Dialogue, Page, CustomItems, Definition, Feedback, Npcs (+2 more)

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 5 - "Datapack"
Cohesion: 0.08
Nodes (4): Config, Validated, Datapack, Recipes

### Community 7 - "Hologram"
Cohesion: 0.09
Nodes (3): ChunkHolds, Chunk, Hologram

### Community 8 - "Gui"
Cohesion: 0.11
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 9 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 10 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 13 - "Redis.java"
Cohesion: 0.11
Nodes (3): Codec, Json, TypeAdapter<>

### Community 14 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 15 - "Database"
Cohesion: 0.14
Nodes (5): Database, DatabaseException, PoolStats, RowMapper, SqlFunction

### Community 24 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 29 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 42 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 46 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 65 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 315 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **53 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `net.minecraft.server.level.ServerPlayer`, `Listener`, `Cuboid`, `.lerp`, `Locations.java`, `map`, `Arena`, `Hologram`, `.addScore`, `list`, `Area`, `net.minecraft.server.level.ServerLevel`, `Region`, `.orient`?**
  _High betweenness centrality (0.128) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `net.minecraft.server.level.ServerPlayer` be split into smaller, more focused modules?**
  _Cohesion score 0.05555555555555555 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `DatabaseType`, `Economy`, `Format`, `MongoRepository.java`, `Redis.java`, `Database`, `Query`, `Row`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05789235639981909 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `DatabaseType`, `DatabaseConfig`, `map`, `Economy`, `Format`, `MongoRepository.java`, `Repository`, `Permissions`, `java.sql.Connection`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.06009783368273934 - nodes in this community are weakly interconnected._
