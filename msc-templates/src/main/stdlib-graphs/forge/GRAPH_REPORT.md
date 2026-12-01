
## Corpus Check
- 78 files · ~36,602 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1432 nodes · 3191 edges · 71 communities (21 shown, 50 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Bar
- MongoRepository
- Codec
- Format
- Cache
- Datapack
- Area
- Vec3
- Repository
- Database
- ColumnType
- Json.java
- Gui
- Hologram
- Hooks
- net.minecraft.network.chat.Component
- Team
- DatabaseType
- Query
- LootTable
- list
- Override
- Listener
- net.minecraft.server.level.ServerPlayer
- Dialogue
- Game
- Row
- TickScheduler
- Region
- Bar
- ParticleEffect
- Messages
- EventBus
- Builder
- Stdlib.java
- Cuboid
- java.sql.Connection
- Players
- Scheduler
- Leaderboard
- forge/Feedback.java
- Schem
- net.minecraft.world.entity.player.Player
- Nametags.java
- Refreshers
- Sidebar
- Randoms
- .end
- Sequence
- GuiLayout
- Builder
- forge/Sounds.java
- Config
- Migration
- Prompt
- RateLimiter
- Phase
- .warmup
- Scheduler.Task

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
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `GuiLayout`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/GuiLayout.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java

## Import Cycles
- None detected.

## Communities (71 total, 50 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (7): PlayerData, Store, WriteBehind, Permissions, Group, GroupEdit, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 5 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 6 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "Area"
Cohesion: 0.12
Nodes (3): Locations, Regions, Area

### Community 10 - "Repository"
Cohesion: 0.13
Nodes (4): Repository, Field, Economy, Account

### Community 11 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, RowMapper

### Community 12 - "ColumnType"
Cohesion: 0.12
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 15 - "Gui"
Cohesion: 0.15
Nodes (4): Gui, GuiClick, Nav, Theme

### Community 22 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 24 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 26 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 29 - "Dialogue"
Cohesion: 0.23
Nodes (4): Dialogue, Builder, Choice, Page

### Community 33 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 37 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 41 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 54 - ".end"
Cohesion: 0.27
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 66 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 305 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **50 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Region`, `ParticleEffect`, `.lerp`, `.warmup`, `Builder`, `Area`, `Cuboid`, `map`, `Gui.java`, `Hologram`, `CommandTree.java`, `Team`, `.orient`, `Listener`, `net.minecraft.server.level.ServerPlayer`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.0528169014084507 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Format`, `Database`, `ColumnType`, `Json.java`, `map`, `Query`, `Row`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.056189640035118525 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Phase`, `Builder`, `Scheduler`, `Gui.java`, `Team`, `.end`, `Listener`, `Builder`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `Bar` be split into smaller, more focused modules?**
  _Cohesion score 0.06464646464646465 - nodes in this community are weakly interconnected._
