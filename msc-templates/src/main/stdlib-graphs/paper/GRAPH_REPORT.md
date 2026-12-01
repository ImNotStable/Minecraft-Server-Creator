
## Corpus Check
- 75 files · ~35,385 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1372 nodes · 3060 edges · 59 communities (23 shown, 36 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 179 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- Dialogue
- Scheduler
- Cache
- MongoRepository
- Cmd
- Datapack
- CommandTree
- Database
- Format
- org.bukkit.event.EventHandler
- Vec3
- map
- Gui
- DatabaseType
- Redis
- ItemBuilder
- Query
- Cmd.java
- java.util.random.RandomGenerator
- Hologram
- VaultBridge.java
- Definition
- Codec
- LootTable
- Area
- org.bukkit.entity.Player
- Redis.java
- Repository
- java.sql.Connection
- Row
- org.bukkit.Location
- Cuboid
- Arena
- Game
- Sidebar
- Economy
- Team
- ParticleEffect
- EventBus
- .end
- Leaderboard
- ColumnType
- Builder
- Listener
- Nametags.java
- Click
- Randoms
- Matchmaker
- TypeAdapter<>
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

## Communities (59 total, 36 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (9): Store, WriteBehind, Group, GroupEdit, Permissions, User, Hooks, PaperPermissions (+1 more)

### Community 1 - "Dialogue"
Cohesion: 0.06
Nodes (11): Builder, Choice, Dialogue, Page, Npcs, PaperScheduler, Task, Pending (+3 more)

### Community 2 - "Scheduler"
Cohesion: 0.06
Nodes (8): Scheduler, Task, Sequence, Scheduler.Task, Step, Bar, Feedback, Sounds

### Community 3 - "Cache"
Cohesion: 0.06
Nodes (13): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+5 more)

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Cmd"
Cohesion: 0.06
Nodes (6): Messages, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 6 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 7 - "CommandTree"
Cohesion: 0.09
Nodes (5): CommandTree, Ctx, Fail, Source, Cooldowns

### Community 8 - "Database"
Cohesion: 0.08
Nodes (5): Database, PoolStats, RowMapper, DatabaseConfig, PaperDatabase

### Community 10 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 11 - "org.bukkit.event.EventHandler"
Cohesion: 0.11
Nodes (3): Listener, Hooks, Listener

### Community 14 - "Gui"
Cohesion: 0.12
Nodes (3): Gui, Nav, Theme

### Community 15 - "DatabaseType"
Cohesion: 0.12
Nodes (8): DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, Col, Table

### Community 16 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 22 - "java.util.random.RandomGenerator"
Cohesion: 0.12
Nodes (4): Region, Region, Region, WeightedRandom

### Community 26 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 27 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 29 - "org.bukkit.entity.Player"
Cohesion: 0.17
Nodes (3): Boards, Shown, Players

### Community 32 - "java.sql.Connection"
Cohesion: 0.20
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 43 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 44 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 46 - "ColumnType"
Cohesion: 0.18
Nodes (10): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+2 more)

### Community 56 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 294 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `org.bukkit.Location`, `Cuboid`, `Arena`, `.orient`, `ParticleEffect`, `Listener`, `list`, `.addScore`, `java.util.random.RandomGenerator`?**
  _High betweenness centrality (0.112) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05365686944634313 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Scheduler`, `Arena`, `Team`, `.end`, `Builder`, `Listener`, `list`, `.addScore`, `Matchmaker`, `Phase`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `Dialogue` be split into smaller, more focused modules?**
  _Cohesion score 0.06349206349206349 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `java.sql.Connection`, `Permissions`, `Economy`, `MongoRepository.java`, `Format`, `map`, `DatabaseType`, `Migration`, `Repository`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.05711263881544157 - nodes in this community are weakly interconnected._
