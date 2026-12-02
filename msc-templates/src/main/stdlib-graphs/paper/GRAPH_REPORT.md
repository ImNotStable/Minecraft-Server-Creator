
## Corpus Check
- 80 files · ~39,814 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1520 nodes · 3416 edges · 70 communities (24 shown, 46 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 204 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Cmd
- CommandTree
- MongoRepository
- Codec
- Database
- DatabaseType
- Datapack
- .mm
- Cache
- Structures.java
- Vec3
- list
- Hologram
- ItemBuilder
- org.bukkit.Location
- Listener
- Economy
- Team
- Gui.java
- Redis.java
- Gui
- Dialogue
- Definition
- java.util.random.RandomGenerator
- Query
- Repository
- LootTable
- PaperScheduler
- Scheduler
- Area
- Override
- Store
- Game
- Permissions
- net.kyori.adventure.text.Component
- Row
- org.bukkit.event.EventHandler
- DatabaseConfig
- PlayerData
- EventBus
- Listener
- org.bukkit.inventory.ItemStack
- Builder
- Cuboid
- Schem
- GroupEdit
- .end
- Prompt
- org.bukkit.entity.Player
- Leaderboard
- .plugin
- Id.java
- Prompt.java
- Randoms
- Sequence
- Builder
- Nametags
- Migration
- Refreshers
- .show
- RateLimiter
- .warmup

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 88 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Listener` - 33 edges
6. `Permissions` - 33 edges
7. `Gui` - 32 edges
8. `Datapack` - 31 edges
9. `Shapes` - 29 edges
10. `Scheduler` - 28 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Shown` --references--> `Sidebar`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Sidebar.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Listener` --implements--> `Listener`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java

## Import Cycles
- None detected.

## Communities (70 total, 46 thin omitted)

### Community 0 - "Cmd"
Cohesion: 0.05
Nodes (7): Messages, Cooldowns, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (6): CommandTree, Ctx, Fail, Source, Durations, Format

### Community 2 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 3 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 4 - "Database"
Cohesion: 0.09
Nodes (6): Database, DatabaseException, PoolStats, RowMapper, SqlFunction, Schema

### Community 5 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 6 - "Datapack"
Cohesion: 0.09
Nodes (3): Config, Validated, Datapack

### Community 7 - ".mm"
Cohesion: 0.10
Nodes (3): Bar, Feedback, Sounds

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 12 - "Hologram"
Cohesion: 0.10
Nodes (3): ChunkHolds, Hologram, Chunk

### Community 16 - "Economy"
Cohesion: 0.13
Nodes (4): Economy, Account, VaultBridge, Handler

### Community 20 - "Gui"
Cohesion: 0.11
Nodes (3): Gui, Click, Nav

### Community 22 - "Dialogue"
Cohesion: 0.17
Nodes (5): Dialogue, Builder, Choice, Page, Npcs

### Community 24 - "java.util.random.RandomGenerator"
Cohesion: 0.13
Nodes (4): Region, Region, Region, WeightedRandom

### Community 27 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 28 - "PaperScheduler"
Cohesion: 0.16
Nodes (3): PaperScheduler, Task, Stdlib

### Community 29 - "Scheduler"
Cohesion: 0.14
Nodes (3): Scheduler, Task, Scheduler.Task

### Community 32 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 43 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 44 - "Listener"
Cohesion: 0.17
Nodes (6): Listener, Phase, ENDING, RUNNING, STARTING, WAITING

### Community 48 - "Schem"
Cohesion: 0.25
Nodes (3): Schem, BlockEntity, Structures

### Community 50 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 52 - "Prompt"
Cohesion: 0.19
Nodes (3): Prompt, Listener, Pending

### Community 58 - "Id.java"
Cohesion: 0.47
Nodes (3): Id, Indexed, Length

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 315 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **46 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `map`, `list`, `Listener`, `Builder`, `Cuboid`, `org.bukkit.Location`, `Team`, `.orient`, `java.util.random.RandomGenerator`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.05081585081585081 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `list`, `Listener`, `Builder`, `Team`, `.end`, `Scheduler`, `Builder`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.0512987012987013 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Store` to `Override`, `MongoRepository`, `Codec`, `Permissions`, `.Permissions`, `DatabaseType`, `map`, `PlayerData`, `GroupEdit`, `Redis.java`, `Prompt.java`, `MongoRepository.java`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
