
## Corpus Check
- 79 files · ~38,182 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1414 nodes · 3158 edges · 63 communities (27 shown, 36 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 182 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- Cmd
- MongoRepository
- org.bukkit.Location
- org.bukkit.event.EventHandler
- .mm
- Datapack
- Npcs.java
- Scheduler
- Format
- Cache
- Vec3
- Gui
- CommandTree
- ColumnType
- MongoRepository.java
- Database
- Redis
- list
- ItemBuilder
- DatabaseType
- Query
- VaultBridge.java
- Definition
- Sidebar
- Codec
- Override
- LootTable
- Repository
- Schem
- Row
- Region
- java.sql.Connection
- org.bukkit.entity.Player
- Arena
- Game
- Cuboid
- Team
- PaperScheduler
- .plugin
- EventBus
- .end
- Leaderboard
- PlayerData
- org.bukkit.inventory.ItemStack
- Builder
- Listener
- Economy
- Nametags.java
- org.bukkit.plugin.Plugin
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
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `PaperScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Stdlib` --references--> `PaperScheduler`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Stdlib.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java

## Import Cycles
- None detected.

## Communities (63 total, 36 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (8): Store, WriteBehind, Group, GroupEdit, Permissions, User, Hooks, PaperPermissions

### Community 1 - "Cmd"
Cohesion: 0.05
Nodes (7): Messages, Cooldowns, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "org.bukkit.Location"
Cohesion: 0.06
Nodes (4): Hologram, Locations, ParticleEffect, Teleports

### Community 4 - "org.bukkit.event.EventHandler"
Cohesion: 0.07
Nodes (5): Listener, Listener, Area, Regions, Listener

### Community 5 - ".mm"
Cohesion: 0.09
Nodes (4): Text, Bar, Feedback, Sounds

### Community 6 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 7 - "Npcs.java"
Cohesion: 0.10
Nodes (6): Builder, Choice, Dialogue, Page, Clicks, Npcs

### Community 8 - "Scheduler"
Cohesion: 0.09
Nodes (7): Scheduler, Task, Sequence, Scheduler.Task, Step, Job, Refreshers

### Community 10 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 11 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 13 - "Gui"
Cohesion: 0.10
Nodes (4): Click, Gui, Nav, Theme

### Community 14 - "CommandTree"
Cohesion: 0.11
Nodes (4): CommandTree, Ctx, Fail, Source

### Community 15 - "ColumnType"
Cohesion: 0.12
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 17 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 18 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 22 - "DatabaseType"
Cohesion: 0.10
Nodes (8): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, PaperDatabase

### Community 28 - "Sidebar"
Cohesion: 0.14
Nodes (3): Boards, Shown, Sidebar

### Community 29 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 30 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 31 - "LootTable"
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

### Community 44 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 45 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 59 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 303 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `Arena`, `Scheduler`, `Team`, `.end`, `Builder`, `Listener`, `.addScore`, `Repository.java`, `Matchmaker`, `Phase`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.06095481670929241 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `Format`, `ColumnType`, `MongoRepository.java`, `Database`, `Economy`, `Query`, `Repository.java`, `VaultBridge.java`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.053939714436805924 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Region`, `org.bukkit.Location`, `Arena`, `Cuboid`, `Listener`, `list`, `.addScore`, `.orient`, `Repository.java`, `.lerp`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
