
## Corpus Check
- 79 files · ~38,328 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1422 nodes · 3178 edges · 67 communities (26 shown, 41 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 183 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Dialogue
- Permissions
- Cmd
- Datapack
- Scheduler
- Area
- Format
- .mm
- Cache
- org.bukkit.event.EventHandler
- Vec3
- Cmd.java
- CommandTree
- ColumnType
- Database
- ItemBuilder
- DatabaseType
- Query
- Gui
- Json.java
- MongoRepository
- Hologram
- VaultBridge.java
- Codec
- Override
- LootTable
- Definition
- arraylist
- Mongo
- Repository
- Schem
- Row
- Region
- java.sql.Connection
- Arena
- Game
- Cuboid
- Override
- Players.java
- Sidebar
- org.bukkit.Location
- Team
- ParticleEffect
- org.bukkit.entity.Player
- org.bukkit.inventory.ItemStack
- Redis
- EventBus
- .end
- Messenger
- Leaderboard
- Builder
- Listener
- Economy
- Nametags.java
- Click
- Randoms
- Matchmaker
- Phase
- RateLimiter
- Migration

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 85 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 34 edges
6. `Gui` - 31 edges
7. `Datapack` - 30 edges
8. `Shapes` - 29 edges
9. `Scheduler` - 28 edges
10. `Store` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Shown` --references--> `Sidebar`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Sidebar.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `PaperScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java

## Import Cycles
- None detected.

## Communities (67 total, 41 thin omitted)

### Community 0 - "Dialogue"
Cohesion: 0.06
Nodes (12): Builder, Choice, Dialogue, Page, Clicks, Npcs, PaperScheduler, Task (+4 more)

### Community 1 - "Permissions"
Cohesion: 0.06
Nodes (8): Store, WriteBehind, Group, GroupEdit, Permissions, User, PaperPermissions, PlayerData

### Community 2 - "Cmd"
Cohesion: 0.05
Nodes (7): Messages, Cooldowns, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 3 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 5 - "Scheduler"
Cohesion: 0.09
Nodes (7): Scheduler, Task, Sequence, Scheduler.Task, Step, Job, Refreshers

### Community 6 - "Area"
Cohesion: 0.09
Nodes (3): Area, Regions, Listener

### Community 7 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 8 - ".mm"
Cohesion: 0.10
Nodes (3): Bar, Feedback, Sounds

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 13 - "CommandTree"
Cohesion: 0.11
Nodes (4): CommandTree, Ctx, Fail, Source

### Community 16 - "ColumnType"
Cohesion: 0.12
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 17 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 19 - "DatabaseType"
Cohesion: 0.10
Nodes (8): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, PaperDatabase

### Community 21 - "Gui"
Cohesion: 0.13
Nodes (3): Gui, Nav, Theme

### Community 26 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 27 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 28 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 33 - "Schem"
Cohesion: 0.21
Nodes (3): BlockEntity, Schem, Structures

### Community 35 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 36 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 40 - "Override"
Cohesion: 0.22
Nodes (3): JedisPubSub, Messenger, Store<>

### Community 46 - "org.bukkit.entity.Player"
Cohesion: 0.23
Nodes (3): Boards, Shown, Teleports

### Community 49 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 50 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 51 - "Messenger"
Cohesion: 0.23
Nodes (3): Messenger, Messenger, Subscription

### Community 63 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 306 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `.lerp`, `Region`, `Arena`, `Cuboid`, `org.bukkit.Location`, `ParticleEffect`, `list`, `map`, `Listener`, `.addScore`, `.orient`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Dialogue` be split into smaller, more focused modules?**
  _Cohesion score 0.056314699792960665 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `MongoRepository.java`, `Format`, `ColumnType`, `Database`, `Query`, `Json.java`, `Economy`, `VaultBridge.java`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05921325051759834 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Arena`, `Scheduler`, `Team`, `list`, `.end`, `Builder`, `Listener`, `.addScore`, `Matchmaker`, `Phase`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.05446853516657853 - nodes in this community are weakly interconnected._
