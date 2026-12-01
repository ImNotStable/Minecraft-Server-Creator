
## Corpus Check
- 79 files · ~38,230 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1416 nodes · 3165 edges · 61 communities (25 shown, 36 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 183 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- Dialogue
- org.bukkit.event.EventHandler
- Cache
- MongoRepository
- org.bukkit.Location
- DatabaseType
- Database
- Datapack
- Scheduler
- .mm
- Vec3
- Gui
- Redis
- ItemBuilder
- Economy
- CustomItems.java
- Redis.java
- Format
- net.kyori.adventure.text.Component
- Repository
- org.bukkit.entity.Player
- Query
- list
- CommandTree
- Codec
- LootTable
- Text.java
- DatabaseConfig
- Messages
- Schem
- Row
- Region
- Arena
- Game
- Cuboid
- Ctx
- Team
- Cmd
- EventBus
- .end
- Leaderboard
- Builder
- Listener
- .dispatch
- Durations
- Cooldowns
- Randoms
- Matchmaker
- BasicCommand
- Phase
- RateLimiter
- Listener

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
- `Cmd` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `PaperScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java

## Import Cycles
- None detected.

## Communities (61 total, 36 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (9): Store, WriteBehind, Group, GroupEdit, Permissions, User, Hooks, PaperPermissions (+1 more)

### Community 1 - "Dialogue"
Cohesion: 0.06
Nodes (11): Builder, Choice, Dialogue, Page, Clicks, Npcs, PaperScheduler, Task (+3 more)

### Community 2 - "org.bukkit.event.EventHandler"
Cohesion: 0.06
Nodes (6): Listener, Hooks, Listener, Area, Regions, Listener

### Community 3 - "Cache"
Cohesion: 0.06
Nodes (13): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+5 more)

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "org.bukkit.Location"
Cohesion: 0.06
Nodes (3): Hologram, Locations, ParticleEffect

### Community 6 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 7 - "Database"
Cohesion: 0.09
Nodes (6): Database, DatabaseException, PoolStats, RowMapper, SqlFunction, Schema

### Community 8 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 9 - "Scheduler"
Cohesion: 0.08
Nodes (8): Scheduler, Task, Sequence, Scheduler.Task, Step, Job, Refreshers, Teleports

### Community 10 - ".mm"
Cohesion: 0.10
Nodes (3): Bar, Feedback, Sounds

### Community 13 - "Gui"
Cohesion: 0.12
Nodes (4): Click, Gui, Nav, Theme

### Community 14 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 16 - "Economy"
Cohesion: 0.14
Nodes (4): Account, Economy, Handler, VaultBridge

### Community 19 - "Format"
Cohesion: 0.13
Nodes (4): Id, Indexed, Length, Format

### Community 20 - "net.kyori.adventure.text.Component"
Cohesion: 0.14
Nodes (3): Boards, Shown, Sidebar

### Community 22 - "org.bukkit.entity.Player"
Cohesion: 0.14
Nodes (3): Nametags, Players, Snapshot

### Community 27 - "CommandTree"
Cohesion: 0.14
Nodes (3): CommandTree, Ctx, Fail

### Community 28 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 29 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 35 - "Schem"
Cohesion: 0.21
Nodes (3): BlockEntity, Schem, Structures

### Community 37 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 44 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 45 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 57 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 303 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `Arena`, `Scheduler`, `Team`, `.end`, `Builder`, `Listener`, `.addScore`, `Matchmaker`, `Gui.java`, `Phase`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05473684210526316 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `MongoRepository.java`, `Row`, `DatabaseType`, `Database`, `Economy`, `Redis.java`, `Format`, `Query`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Should `Dialogue` be split into smaller, more focused modules?**
  _Cohesion score 0.05924920850293985 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Cmd.java`, `Region`, `Arena`, `org.bukkit.Location`, `Cuboid`, `Structures.java`, `Listener`, `.addScore`, `.orient`, `Gui.java`, `.lerp`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Should `org.bukkit.event.EventHandler` be split into smaller, more focused modules?**
  _Cohesion score 0.06448087431693988 - nodes in this community are weakly interconnected._
