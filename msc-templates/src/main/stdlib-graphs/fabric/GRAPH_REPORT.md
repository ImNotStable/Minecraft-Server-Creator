
## Corpus Check
- 75 files · ~33,835 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1327 nodes · 2959 edges · 59 communities (21 shown, 38 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 192 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Scheduler
- Permissions
- CommandTree
- MongoRepository.java
- Bar
- Redis
- Database
- Cache
- DatabaseType
- net.minecraft.world.item.ItemStack
- Vec3
- Datapack
- Gui
- Datapack.java
- Area
- Gui.java
- Hooks
- Query
- Team
- list
- Repository
- Dialogue
- Codec
- Override
- LootTable
- net.minecraft.network.chat.Component
- Game
- Json.java
- Hologram
- java.sql.Connection
- Row
- Listener
- CommandTree.java
- .update
- Format
- Cuboid
- net.minecraft.server.level.ServerLevel
- net.minecraft.server.level.ServerPlayer
- .end
- Messages
- EventBus
- Arena
- Leaderboard
- Npcs.java
- Override
- Nametags.java
- Builder
- Randoms
- Config
- .apply
- Phase
- RateLimiter
- Locations.java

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

## Communities (59 total, 38 thin omitted)

### Community 0 - "Scheduler"
Cohesion: 0.05
Nodes (11): Bar, Pending, Prompt, Teleports, Entry, TickScheduler, Scheduler, Task (+3 more)

### Community 1 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 2 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 3 - "MongoRepository.java"
Cohesion: 0.06
Nodes (6): Id, Indexed, Length, Mongo, Store<>, MongoRepository

### Community 4 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 5 - "Redis"
Cohesion: 0.08
Nodes (8): Messenger, Messenger, Subscription, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 6 - "Database"
Cohesion: 0.09
Nodes (4): Database, PoolStats, RowMapper, DatabaseConfig

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 9 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.12
Nodes (3): CustomItems, Definition, ItemBuilder

### Community 12 - "Gui"
Cohesion: 0.13
Nodes (5): Gui, GuiClick, Menu, Nav, Theme

### Community 15 - "Area"
Cohesion: 0.15
Nodes (3): Area, Regions, Region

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

### Community 26 - "net.minecraft.network.chat.Component"
Cohesion: 0.16
Nodes (3): Feedback, Sidebar, State

### Community 31 - "java.sql.Connection"
Cohesion: 0.20
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 41 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 44 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 56 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 286 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **38 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Scheduler`, `Listener`, `Cuboid`, `net.minecraft.server.level.ServerLevel`, `.orient`, `map`, `Arena`, `Npcs.java`, `Area`, `Override`, `Team`, `list`, `Locations.java`, `Hologram`?**
  _High betweenness centrality (0.141) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.05093167701863354 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository.java`, `Redis`, `DatabaseType`, `map`, `Codec`, `Override`, `Repository.java`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Scheduler`, `Listener`, `.end`, `Arena`, `map`, `Team`, `Builder`, `Phase`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05920745920745921 - nodes in this community are weakly interconnected._
