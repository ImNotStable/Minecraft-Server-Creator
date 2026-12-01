
## Corpus Check
- 78 files · ~36,644 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1435 nodes · 3193 edges · 70 communities (23 shown, 47 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Bar
- MongoRepository
- Codec
- Datapack
- Regions.java
- Cache
- Vec3
- Repository
- Gui
- Database
- ColumnType
- Format
- Hologram
- Json.java
- Team
- DatabaseType
- list
- Query
- ItemBuilder
- LootTable
- ParticleEffect
- Override
- Scheduler
- net.minecraft.server.level.ServerPlayer
- Dialogue
- Stdlib.java
- Messages
- Row
- Listener
- .scheduler
- net.minecraft.network.chat.Component
- EventBus
- Builder
- Game
- Cuboid
- java.sql.Connection
- Players
- .end
- CommandTree.java
- Leaderboard
- Bar
- Schem
- Refreshers
- Hooks
- net.minecraft.world.entity.player.Player
- Nametags.java
- .init
- Override
- Task
- Sidebar
- Randoms
- Builder
- Migration
- RateLimiter
- Locations
- Phase
- Scheduler.Task
- Sounds

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 101 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Gui` - 39 edges
6. `Permissions` - 32 edges
7. `Datapack` - 31 edges
8. `CommandTree` - 29 edges
9. `Shapes` - 29 edges
10. `Scheduler` - 29 edges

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

## Communities (70 total, 47 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (7): Store, WriteBehind, Permissions, Group, GroupEdit, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 5 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 7 - "Regions.java"
Cohesion: 0.12
Nodes (3): Region, Regions, Area

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "Repository"
Cohesion: 0.13
Nodes (4): Repository, Field, Economy, Account

### Community 11 - "Gui"
Cohesion: 0.12
Nodes (5): GuiLayout, Gui, GuiClick, Nav, Theme

### Community 12 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, RowMapper

### Community 13 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 14 - "Format"
Cohesion: 0.11
Nodes (4): Id, Indexed, Length, Format

### Community 18 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 22 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 24 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 26 - "Scheduler"
Cohesion: 0.16
Nodes (3): Scheduler, Sequence, Step

### Community 28 - "Dialogue"
Cohesion: 0.23
Nodes (4): Dialogue, Builder, Choice, Page

### Community 36 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 40 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 42 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 56 - "Task"
Cohesion: 0.38
Nodes (3): Task, TickScheduler, Entry

### Community 66 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 308 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **47 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `Locations`, `.lerp`, `Builder`, `map`, `Cuboid`, `Regions.java`, `net.minecraft.server.level.ServerPlayer`, `Hologram`, `ParticleEffect`, `Override`, `FileStore.java`, `.orient`?**
  _High betweenness centrality (0.116) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.0528169014084507 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `Database`, `ColumnType`, `Format`, `Json.java`, `Query`, `MongoRepository.java`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.056189640035118525 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `Phase`, `Builder`, `map`, `.end`, `Team`, `Task`, `Scheduler`, `Builder`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.06203007518796992 - nodes in this community are weakly interconnected._
