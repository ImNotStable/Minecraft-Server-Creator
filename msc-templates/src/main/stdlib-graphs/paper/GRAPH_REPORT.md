
## Corpus Check
- 79 files · ~38,079 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1452 nodes · 3235 edges · 63 communities (24 shown, 39 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 201 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Dialogue
- MongoRepository.java
- Cmd
- Format
- Structures.java
- Json.java
- CommandTree
- Redis
- Datapack
- org.bukkit.event.EventHandler
- .mm
- Cache
- Vec3
- Database
- org.bukkit.inventory.ItemStack
- Repository
- ColumnType
- org.bukkit.Location
- DatabaseType
- Team
- Scheduler
- Listener
- ItemBuilder
- Hologram
- Store
- Query
- Definition
- Game
- LootTable
- Permissions
- org.bukkit.entity.Player
- Override
- Text.java
- Row
- net.kyori.adventure.text.Component
- EventBus
- Region
- Cuboid
- Players.java
- java.sql.Connection
- Builder
- GroupEdit
- Leaderboard
- Gui.java
- PlayerData
- PaperPermissions
- .repeat
- Randoms
- Builder
- Listener
- Matchmaker
- Nametags
- Migration
- .show
- RateLimiter
- CustomItems
- GuiLayout
- WeightedRandom

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 88 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Permissions` - 33 edges
6. `Gui` - 32 edges
7. `Datapack` - 31 edges
8. `Shapes` - 29 edges
9. `Scheduler` - 28 edges
10. `Store` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Shown` --references--> `Sidebar`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Sidebar.java
- `Cmd` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Listener` --implements--> `Listener`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java

## Import Cycles
- None detected.

## Communities (63 total, 39 thin omitted)

### Community 0 - "Dialogue"
Cohesion: 0.06
Nodes (11): Dialogue, Builder, Choice, Page, Npcs, Clicks, PaperScheduler, Task (+3 more)

### Community 1 - "MongoRepository.java"
Cohesion: 0.06
Nodes (6): Id, Indexed, Length, Mongo, Store<>, MongoRepository

### Community 2 - "Cmd"
Cohesion: 0.06
Nodes (6): Messages, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 3 - "Format"
Cohesion: 0.06
Nodes (4): Durations, Format, VaultBridge, Handler

### Community 4 - "Structures.java"
Cohesion: 0.08
Nodes (4): Schem, BlockEntity, Recipes, Structures

### Community 5 - "Json.java"
Cohesion: 0.08
Nodes (5): Codec, Codec<>, FileStore, Json, TypeAdapter<>

### Community 6 - "CommandTree"
Cohesion: 0.08
Nodes (5): CommandTree, Ctx, Fail, Source, Cooldowns

### Community 7 - "Redis"
Cohesion: 0.08
Nodes (8): Messenger, Messenger, Subscription, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 8 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 10 - ".mm"
Cohesion: 0.10
Nodes (3): Bar, Feedback, Sounds

### Community 12 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 14 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, RowMapper

### Community 15 - "org.bukkit.inventory.ItemStack"
Cohesion: 0.12
Nodes (4): Gui, Click, Nav, Theme

### Community 16 - "Repository"
Cohesion: 0.15
Nodes (4): Repository, Field, Economy, Account

### Community 17 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 19 - "DatabaseType"
Cohesion: 0.08
Nodes (8): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, PaperDatabase

### Community 21 - "Scheduler"
Cohesion: 0.12
Nodes (6): Scheduler, Task, Sequence, Scheduler.Task, Step, Teleports

### Community 22 - "Listener"
Cohesion: 0.12
Nodes (6): Listener, Phase, ENDING, RUNNING, STARTING, WAITING

### Community 29 - "Game"
Cohesion: 0.15
Nodes (8): Game, Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 30 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 33 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 37 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 38 - "Region"
Cohesion: 0.17
Nodes (3): Region, Region, Region

### Community 42 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 305 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **39 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Region`, `Cuboid`, `.orient`, `Builder`, `org.bukkit.Location`, `Builder`, `Team`, `Listener`, `list`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Dialogue` be split into smaller, more focused modules?**
  _Cohesion score 0.05924920850293985 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Builder`, `Team`, `list`, `Matchmaker`, `Listener`, `Scheduler`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `MongoRepository.java` be split into smaller, more focused modules?**
  _Cohesion score 0.0633879781420765 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `MongoRepository.java`, `Format`, `Row`, `Json.java`, `map`, `Database`, `ColumnType`, `Query`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.05727644652250146 - nodes in this community are weakly interconnected._
