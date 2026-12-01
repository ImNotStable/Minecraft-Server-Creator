
## Corpus Check
- 79 files · ~37,816 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1423 nodes · 3186 edges · 67 communities (24 shown, 43 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- Scheduler
- CommandTree
- MongoRepository
- Bar
- Datapack
- Gui
- DatabaseType
- Format
- Cache
- Vec3
- Structures.java
- net.minecraft.server.level.ServerPlayer
- Redis
- Hologram
- net.minecraft.network.chat.Component
- Database
- Query
- Area
- ItemBuilder.java
- java.util.random.RandomGenerator
- Dialogue
- Codec
- Override
- LootTable
- net.minecraft.server.level.ServerLevel
- Stdlib.java
- Json.java
- Repository
- Row
- Listener
- DatabaseConfig
- java.sql.Connection
- .update
- Arena
- Game
- Cuboid
- Npcs.java
- net.minecraft.world.entity.player.Player
- .end
- Team
- Messages
- EventBus
- Leaderboard
- net.minecraft.world.item.ItemStack
- Hooks
- Sidebar
- Nametags.java
- Builder
- Randoms
- .apply
- .phase
- RateLimiter
- CustomItems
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
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Hooks.java → src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/TickScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-fabric/io/github/imnotstable/msc/stdlib/fabric/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java

## Import Cycles
- None detected.

## Communities (67 total, 43 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "Scheduler"
Cohesion: 0.06
Nodes (10): Bar, Pending, Prompt, Entry, TickScheduler, Scheduler, Task, Sequence (+2 more)

### Community 2 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 5 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 6 - "Gui"
Cohesion: 0.08
Nodes (7): Gui, GuiClick, Nav, Theme, GuiLayout, Job, Refreshers

### Community 7 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 8 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 11 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, BlockEntity, Schem

### Community 12 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.12
Nodes (3): Feedback, Players, Snapshot

### Community 13 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 17 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 19 - "Area"
Cohesion: 0.18
Nodes (3): Area, Regions, Region

### Community 21 - "java.util.random.RandomGenerator"
Cohesion: 0.13
Nodes (3): Region, Region, WeightedRandom

### Community 22 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 23 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 24 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 25 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 38 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 45 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 49 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 62 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 313 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **43 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Locations.java`, `Gui.java`, `Listener`, `Arena`, `Cuboid`, `Npcs.java`, `Hologram`, `.init`, `.addScore`, `Area`, `.orient`, `java.util.random.RandomGenerator`, `map`, `net.minecraft.server.level.ServerLevel`, `list`?**
  _High betweenness centrality (0.116) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Json.java`, `Row`, `.update`, `DatabaseType`, `Format`, `Database`, `Query`, `Repository.java`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.05501165501165501 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Gui.java`, `Scheduler`, `Listener`, `Arena`, `.end`, `Team`, `.addScore`, `Builder`, `.phase`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05920745920745921 - nodes in this community are weakly interconnected._
