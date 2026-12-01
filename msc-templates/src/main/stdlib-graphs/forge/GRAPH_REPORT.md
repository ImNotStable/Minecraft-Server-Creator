
## Corpus Check
- 78 files · ~36,113 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1409 nodes · 3132 edges · 62 communities (22 shown, 40 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- CommandTree
- Gui
- Permissions
- Bar
- MongoRepository
- Codec
- ColumnType
- Cache
- Format
- Repository
- Datapack
- Vec3
- Stdlib.java
- Database
- Redis.java
- Hooks
- Task
- java.util.random.RandomGenerator
- net.minecraft.server.level.ServerPlayer
- Scheduler
- Query
- LootTable
- java.sql.Connection
- Override
- ItemBuilder
- Dialogue
- Sidebar.java
- Row
- net.minecraft.network.chat.Component
- Hologram
- ParticleEffect
- EventBus
- Listener
- Messages
- Builder
- Game
- Cuboid
- Bar
- .end
- Team
- Leaderboard
- Schem
- Nametags.java
- Randoms
- forge/Sounds.java
- Locations
- Config
- Migration
- RateLimiter
- Phase
- .warmup

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 99 edges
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
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Hooks.java → src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/TickScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (62 total, 40 thin omitted)

### Community 0 - "CommandTree"
Cohesion: 0.05
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 1 - "Gui"
Cohesion: 0.06
Nodes (10): Gui, GuiClick, Menu, Nav, Theme, Players, Snapshot, GuiLayout (+2 more)

### Community 2 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Permissions, Group, GroupEdit, User

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 6 - "ColumnType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Repository"
Cohesion: 0.12
Nodes (4): Repository, Field, Economy, Account

### Community 14 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, DatabaseConfig

### Community 16 - "Hooks"
Cohesion: 0.12
Nodes (3): CustomItems, Hooks, Stdlib

### Community 17 - "Task"
Cohesion: 0.15
Nodes (5): Prompt, Pending, TickScheduler, Entry, Task

### Community 18 - "java.util.random.RandomGenerator"
Cohesion: 0.11
Nodes (4): Region, Region, Region, WeightedRandom

### Community 21 - "Scheduler"
Cohesion: 0.13
Nodes (4): Scheduler, Sequence, Scheduler.Task, Step

### Community 23 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 24 - "java.sql.Connection"
Cohesion: 0.17
Nodes (4): DatabaseException, RowMapper, SqlFunction, Schema

### Community 25 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 27 - "Dialogue"
Cohesion: 0.23
Nodes (4): Dialogue, Builder, Choice, Page

### Community 36 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 46 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 59 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 298 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Database` connect `Database` to `Permissions`, `ColumnType`, `Format`, `Repository`, `Repository.java`, `java.sql.Connection`, `Migration`, `list`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.053830227743271224 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Listener`, `Builder`, `.join`, `.addScore`, `.end`, `Team`, `Task`, `Scheduler`, `Phase`, `Gui.java`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **Should `Gui` be split into smaller, more focused modules?**
  _Cohesion score 0.05548654244306418 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Hologram`, `ParticleEffect`, `Builder`, `Cuboid`, `Stdlib.java`, `map`, `.addScore`, `.join`, `.orient`, `java.util.random.RandomGenerator`, `net.minecraft.server.level.ServerPlayer`, `Locations`, `.warmup`, `Gui.java`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05507246376811594 - nodes in this community are weakly interconnected._
