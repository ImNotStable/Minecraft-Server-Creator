
## Corpus Check
- 75 files · ~35,645 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1375 nodes · 3078 edges · 62 communities (26 shown, 36 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 179 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- org.bukkit.event.EventHandler
- Cmd
- MongoRepository
- CommandTree
- Format
- Datapack
- .mm
- Cache
- Vec3
- ColumnType
- Database
- .plugin
- Redis
- DatabaseType
- org.bukkit.entity.Player
- Hologram
- org.bukkit.Location
- Query
- Game
- Team
- net.kyori.adventure.text.Component
- Sidebar
- Codec
- Override
- Listener
- LootTable
- Dialogue
- Gui
- Repository
- Json.java
- Definition
- Region
- Row
- Scheduler
- Npcs.java
- java.sql.Connection
- ItemBuilder
- Cuboid
- arraylist
- org.bukkit.inventory.ItemStack
- Arena
- EventBus
- Leaderboard
- Economy
- Prompt
- Sequence
- Randoms
- Matchmaker
- Reason
- Phase
- RateLimiter
- Listener
- Migration
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 85 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 34 edges
6. `Gui` - 31 edges
7. `Datapack` - 30 edges
8. `Shapes` - 29 edges
9. `Store` - 26 edges
10. `Scheduler` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Cmd` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (62 total, 36 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (9): Store, WriteBehind, Group, GroupEdit, Permissions, User, PaperPermissions, Hooks (+1 more)

### Community 1 - "org.bukkit.event.EventHandler"
Cohesion: 0.06
Nodes (6): Listener, Hooks, Listener, Area, Regions, Listener

### Community 2 - "Cmd"
Cohesion: 0.06
Nodes (6): Messages, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 3 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "CommandTree"
Cohesion: 0.07
Nodes (6): CommandTree, Ctx, Fail, Source, Cooldowns, Durations

### Community 5 - "Format"
Cohesion: 0.07
Nodes (6): Id, Indexed, Length, Format, Handler, VaultBridge

### Community 6 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 7 - ".mm"
Cohesion: 0.09
Nodes (3): Bar, Feedback, Sounds

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "ColumnType"
Cohesion: 0.12
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 11 - "Database"
Cohesion: 0.11
Nodes (3): Database, PoolStats, RowMapper

### Community 12 - ".plugin"
Cohesion: 0.14
Nodes (3): PaperScheduler, Task, Stdlib

### Community 13 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 15 - "DatabaseType"
Cohesion: 0.10
Nodes (8): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, PaperDatabase

### Community 16 - "org.bukkit.entity.Player"
Cohesion: 0.16
Nodes (3): Nametags, Players, Snapshot

### Community 25 - "Sidebar"
Cohesion: 0.14
Nodes (3): Boards, Shown, Sidebar

### Community 26 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 27 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 29 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 30 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 36 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 39 - "Scheduler"
Cohesion: 0.18
Nodes (3): Scheduler, Task, Teleports

### Community 41 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 48 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 56 - "Reason"
Cohesion: 0.29
Nodes (6): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result

### Community 57 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 292 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Region`, `Cuboid`, `Arena`, `.orient`, `list`, `org.bukkit.Location`, `Team`, `Listener`, `uuid`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05516475379489078 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Json.java`, `Format`, `MongoRepository.java`, `Row`, `ColumnType`, `Database`, `Economy`, `Query`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Should `org.bukkit.event.EventHandler` be split into smaller, more focused modules?**
  _Cohesion score 0.06448087431693988 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Scheduler`, `Arena`, `Matchmaker`, `Team`, `Reason`, `Phase`, `Listener`, `uuid`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.061952861952861954 - nodes in this community are weakly interconnected._
