
## Corpus Check
- 74 files · ~33,102 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1305 nodes · 2892 edges · 73 communities (21 shown, 52 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 192 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- DatabaseType
- Datapack
- Format
- Cache
- Vec3
- Hologram
- Database
- TickScheduler
- list
- Query
- Team
- Hooks
- MongoRepository
- net.minecraft.world.item.ItemStack
- Codec
- Override
- LootTable
- Dialogue
- Mongo
- ParticleEffect
- Repository
- Area
- Game
- Json.java
- Gui
- net.minecraft.server.level.ServerPlayer
- Row
- Listener
- java.sql.Connection
- Npcs
- Region
- Bar
- Text.java
- Cuboid
- Override
- net.kyori.adventure.audience.Audience
- .update
- Arena
- .end
- Redis
- EventBus
- Messenger
- Scheduler
- Leaderboard
- DatabaseConfig
- Bar
- net.minecraft.network.chat.Component
- Menu
- Sidebar
- .left
- Builder
- forge/Sounds.java
- Sequence
- Randoms
- ui/Sounds.java
- Phase
- RateLimiter
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 96 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 33 edges
6. `Datapack` - 30 edges
7. `Shapes` - 29 edges
8. `Scheduler` - 27 edges
9. `CommandTree` - 26 edges
10. `Store` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Bar` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Hooks.java → src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/TickScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (73 total, 52 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 3 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 4 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 5 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 7 - "Hologram"
Cohesion: 0.11
Nodes (3): Hologram, Lang, Messages

### Community 8 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 13 - "Hooks"
Cohesion: 0.14
Nodes (3): CustomItems, Hooks, Stdlib

### Community 17 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 18 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 19 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 20 - "Dialogue"
Cohesion: 0.22
Nodes (4): Builder, Choice, Dialogue, Page

### Community 28 - "Gui"
Cohesion: 0.19
Nodes (3): Gui, GuiClick, Nav

### Community 32 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 34 - "Region"
Cohesion: 0.17
Nodes (3): Region, Region, Region

### Community 39 - "Override"
Cohesion: 0.22
Nodes (3): JedisPubSub, Messenger, Store<>

### Community 43 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 46 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 47 - "Messenger"
Cohesion: 0.23
Nodes (3): Messenger, Messenger, Subscription

### Community 68 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 286 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **52 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Npcs`, `Region`, `Npcs.java`, `Cuboid`, `Hologram`, `.lerp`, `list`, `Arena`, `Team`, `map`, `Gui.java`, `ParticleEffect`, `Area`, `.orient`, `Listener`?**
  _High betweenness centrality (0.136) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `DatabaseType`, `Redis`, `map`, `Codec`, `Override`, `Mongo`, `MongoRepository.java`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06009615384615385 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `DatabaseType`, `Format`, `Database`, `.update`, `Query`, `Repository.java`, `Json.java`, `Row`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `DatabaseType` be split into smaller, more focused modules?**
  _Cohesion score 0.07293868921775898 - nodes in this community are weakly interconnected._
