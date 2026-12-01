
## Corpus Check
- 77 files · ~37,664 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1398 nodes · 3133 edges · 70 communities (23 shown, 47 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 181 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- Dialogue
- MongoRepository
- Datapack
- Database
- Format
- .mm
- Area
- Cache
- Vec3
- Redis
- Gui
- DatabaseType
- Team
- ItemBuilder
- Query
- org.bukkit.entity.Player
- Text.java
- Definition
- Codec
- Override
- LootTable
- Hologram
- Listener
- list
- Json.java
- Repository
- org.bukkit.Location
- Game
- Messages
- Scheduler
- net.kyori.adventure.text.Component
- Schem
- Row
- DatabaseConfig
- Economy
- Arena
- Cuboid
- Ctx
- ParticleEffect
- Cmd
- EventBus
- Leaderboard
- org.bukkit.event.EventHandler
- Override
- Economy.java
- CommandTree
- ColumnType
- .end
- Click
- .dispatch
- Ctx
- Sequence
- Durations
- Nametags.java
- Cooldowns
- CustomItems
- Randoms
- BasicCommand
- Reason
- Migration
- Phase
- RateLimiter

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
- `Shown` --references--> `Sidebar`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Sidebar.java
- `Cmd` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java

## Import Cycles
- None detected.

## Communities (70 total, 47 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (10): Store, WriteBehind, Group, GroupEdit, Permissions, User, Hooks, PaperPermissions (+2 more)

### Community 1 - "Dialogue"
Cohesion: 0.06
Nodes (11): Builder, Choice, Dialogue, Page, Clicks, Npcs, PaperScheduler, Task (+3 more)

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 4 - "Database"
Cohesion: 0.10
Nodes (6): Database, DatabaseException, PoolStats, RowMapper, SqlFunction, Schema

### Community 5 - "Format"
Cohesion: 0.08
Nodes (3): Format, Handler, VaultBridge

### Community 6 - ".mm"
Cohesion: 0.10
Nodes (3): Bar, Feedback, Sounds

### Community 7 - "Area"
Cohesion: 0.09
Nodes (4): Region, Area, Regions, Listener

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 11 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 12 - "Gui"
Cohesion: 0.13
Nodes (3): Gui, Nav, Theme

### Community 13 - "DatabaseType"
Cohesion: 0.13
Nodes (8): DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, Col, Table

### Community 18 - "org.bukkit.entity.Player"
Cohesion: 0.17
Nodes (4): Boards, Shown, Players, Snapshot

### Community 21 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 22 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 23 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 34 - "Scheduler"
Cohesion: 0.17
Nodes (3): Scheduler, Task, Scheduler.Task

### Community 37 - "Schem"
Cohesion: 0.21
Nodes (3): BlockEntity, Schem, Structures

### Community 47 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 52 - "Economy.java"
Cohesion: 0.42
Nodes (3): Id, Indexed, Length

### Community 54 - "ColumnType"
Cohesion: 0.18
Nodes (10): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+2 more)

### Community 66 - "Reason"
Cohesion: 0.29
Nodes (6): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result

### Community 68 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 298 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **47 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `Gui.java`, `Reason`, `Scheduler`, `Phase`, `Arena`, `Team`, `.end`, `Listener`?**
  _High betweenness centrality (0.104) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05126582278481013 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `MongoRepository.java`, `Database`, `Format`, `Row`, `Economy`, `DatabaseType`, `Query`, `Economy.java`, `Json.java`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Should `Dialogue` be split into smaller, more focused modules?**
  _Cohesion score 0.06451612903225806 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Gui.java`, `Area`, `Arena`, `Cuboid`, `.orient`, `ParticleEffect`, `Team`, `Override`, `Listener`, `list`, `org.bukkit.Location`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
