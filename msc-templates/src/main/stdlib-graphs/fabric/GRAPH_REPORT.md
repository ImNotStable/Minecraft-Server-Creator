
## Corpus Check
- 80 files · ~38,995 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1440 nodes · 3245 edges · 64 communities (23 shown, 41 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Scheduler
- Permissions
- CommandTree
- MongoRepository
- Cache
- Bar
- DatabaseType
- Datapack
- Vec3
- Hologram
- list
- Structures.java
- Area
- Redis
- MongoRepository.java
- Gui
- Hooks
- Dialogue
- Query
- Format
- Database
- ItemBuilder.java
- net.minecraft.world.item.ItemStack
- net.minecraft.network.chat.Component
- Codec
- LootTable
- Regions.java
- Repository
- Row
- Region
- .update
- Listener
- net.minecraft.server.level.ServerPlayer
- DatabaseConfig
- net.minecraft.server.level.ServerLevel
- net.minecraft.world.entity.player.Player
- Arena
- Game
- Cuboid
- java.sql.Connection
- Players
- Messages
- .end
- Team
- EventBus
- Leaderboard
- Id.java
- Nametags.java
- Refreshers
- Sidebar
- Builder
- Randoms
- .phase
- RateLimiter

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
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Hooks.java → src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/TickScheduler.java
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java

## Import Cycles
- None detected.

## Communities (64 total, 41 thin omitted)

### Community 0 - "Scheduler"
Cohesion: 0.05
Nodes (11): Bar, Pending, Prompt, Teleports, Entry, TickScheduler, Scheduler, Task (+3 more)

### Community 1 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 2 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Cache"
Cohesion: 0.06
Nodes (13): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+5 more)

### Community 5 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 6 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 7 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 9 - "Hologram"
Cohesion: 0.11
Nodes (3): Chunk, Hologram, ChunkHolds

### Community 12 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, BlockEntity, Schem

### Community 13 - "Area"
Cohesion: 0.17
Nodes (3): Area, Position, Regions

### Community 14 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 16 - "Gui"
Cohesion: 0.13
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 18 - "Dialogue"
Cohesion: 0.18
Nodes (5): Npcs, Builder, Choice, Dialogue, Page

### Community 21 - "Database"
Cohesion: 0.14
Nodes (3): Database, PoolStats, RowMapper

### Community 27 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 28 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 32 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 44 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 47 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 49 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 54 - "Id.java"
Cohesion: 0.47
Nodes (3): Id, Indexed, Length

### Community 61 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 315 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Scheduler`, `Region`, `Listener`, `net.minecraft.server.level.ServerLevel`, `Hologram`, `Arena`, `map`, `Cuboid`, `Area`, `.addScore`, `Npcs.java`, `.orient`, `Gui.java`, `Regions.java`, `.lerp`?**
  _High betweenness centrality (0.126) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.05093167701863354 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `.update`, `Repository.java`, `DatabaseType`, `MongoRepository.java`, `Query`, `Database`, `Row`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `.update`, `Permissions`, `DatabaseConfig`, `Repository.java`, `DatabaseType`, `map`, `java.sql.Connection`, `Repository`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06009615384615385 - nodes in this community are weakly interconnected._
