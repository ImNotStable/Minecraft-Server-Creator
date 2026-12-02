
## Corpus Check
- 80 files · ~39,369 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1455 nodes · 3268 edges · 70 communities (25 shown, 45 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 185 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Cmd
- MongoRepository
- Scheduler
- Datapack
- DatabaseType
- .mm
- Format
- Cache
- Vec3
- CommandTree
- ItemBuilder
- Economy
- Redis
- Hologram
- Gui
- Text.java
- Database
- Team
- java.util.random.RandomGenerator
- Query
- net.kyori.adventure.text.Component
- Store
- Game
- Permissions
- Codec
- Override
- LootTable
- Dialogue
- Json.java
- .update
- Repository
- Listener
- Definition
- Schem
- Row
- org.bukkit.Location
- Listener
- DatabaseConfig
- .plugin
- Builder
- org.bukkit.entity.Player
- Cuboid
- Task
- Area
- .of
- GroupEdit
- PaperScheduler
- org.bukkit.event.EventHandler
- PlayerData
- EventBus
- Leaderboard
- Click
- PaperPermissions
- Nametags.java
- Randoms
- Builder
- Matchmaker
- Reason
- GuiLayout.java
- Migration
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
9. `Scheduler` - 28 edges
10. `Store` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java
- `PaperPermissions` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperPermissions.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java

## Import Cycles
- None detected.

## Communities (70 total, 45 thin omitted)

### Community 0 - "Cmd"
Cohesion: 0.05
Nodes (7): Messages, Cooldowns, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 1 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 2 - "Scheduler"
Cohesion: 0.06
Nodes (9): Scheduler, Task, Sequence, Scheduler.Task, Step, Job, Refreshers, ParticleEffect (+1 more)

### Community 3 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 4 - "DatabaseType"
Cohesion: 0.09
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 5 - ".mm"
Cohesion: 0.10
Nodes (3): Bar, Feedback, Sounds

### Community 6 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 9 - "CommandTree"
Cohesion: 0.11
Nodes (4): CommandTree, Ctx, Fail, Source

### Community 11 - "Economy"
Cohesion: 0.12
Nodes (4): Account, Economy, Handler, VaultBridge

### Community 13 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 14 - "Hologram"
Cohesion: 0.11
Nodes (3): ChunkHolds, Chunk, Hologram

### Community 16 - "Gui"
Cohesion: 0.13
Nodes (3): Gui, Nav, Theme

### Community 19 - "Database"
Cohesion: 0.12
Nodes (4): Database, DatabaseException, PoolStats, RowMapper

### Community 21 - "java.util.random.RandomGenerator"
Cohesion: 0.12
Nodes (4): Region, Region, Region, WeightedRandom

### Community 23 - "net.kyori.adventure.text.Component"
Cohesion: 0.14
Nodes (3): Boards, Shown, Sidebar

### Community 27 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 28 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 29 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 30 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 37 - "Schem"
Cohesion: 0.21
Nodes (3): BlockEntity, Schem, Structures

### Community 40 - "Listener"
Cohesion: 0.12
Nodes (6): Listener, Phase, ENDING, RUNNING, STARTING, WAITING

### Community 48 - "Task"
Cohesion: 0.22
Nodes (3): Task, Pending, Prompt

### Community 55 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 65 - "Reason"
Cohesion: 0.29
Nodes (6): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 306 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **45 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `Matchmaker`, `Reason`, `Scheduler`, `Listener`, `Builder`, `Team`, `Gui.java`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.05446853516657853 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Scheduler`, `org.bukkit.Location`, `Listener`, `map`, `Builder`, `Cuboid`, `.orient`, `Team`, `java.util.random.RandomGenerator`, `Gui.java`, `Builder`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `.update`, `MongoRepository.java`, `DatabaseType`, `Row`, `Format`, `Economy`, `Database`, `Query`, `Json.java`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.057329462989840346 - nodes in this community are weakly interconnected._
