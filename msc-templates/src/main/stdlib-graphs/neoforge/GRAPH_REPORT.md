
## Corpus Check
- 79 files · ~37,442 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1415 nodes · 3163 edges · 64 communities (24 shown, 40 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 203 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- Scheduler
- CommandTree
- MongoRepository.java
- Bar
- Redis
- Datapack
- Cache
- Vec3
- Repository
- Structures.java
- Datapack.java
- Database
- Area
- Hologram
- ColumnType
- DatabaseType
- Query
- Team
- ItemBuilder
- Format
- Gui
- Hooks
- Codec
- Override
- LootTable
- Dialogue
- net.minecraft.server.level.ServerPlayer
- list
- Game
- Npcs.java
- Json.java
- Region
- Row
- Listener
- Messages
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- Cuboid
- net.minecraft.world.entity.player.Player
- net.minecraft.world.item.ItemStack
- Sidebar
- Arena
- .end
- EventBus
- Leaderboard
- net.minecraft.network.chat.Component
- Nametags.java
- Builder
- Refreshers
- GuiLayout
- Randoms
- Migration
- Phase
- RateLimiter

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 98 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Gui` - 38 edges
6. `Permissions` - 33 edges
7. `Datapack` - 30 edges
8. `Scheduler` - 30 edges
9. `Shapes` - 29 edges
10. `CommandTree` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `GuiLayout`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/GuiLayout.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Hooks.java → src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/TickScheduler.java

## Import Cycles
- None detected.

## Communities (64 total, 40 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "Scheduler"
Cohesion: 0.05
Nodes (11): Scheduler, Task, Sequence, Scheduler.Task, Step, Bar, Pending, Prompt (+3 more)

### Community 2 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 3 - "MongoRepository.java"
Cohesion: 0.06
Nodes (6): Id, Indexed, Length, Mongo, Store<>, MongoRepository

### Community 4 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 5 - "Redis"
Cohesion: 0.08
Nodes (8): Messenger, Messenger, Subscription, Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 6 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 9 - "Repository"
Cohesion: 0.14
Nodes (4): Field, Repository, Account, Economy

### Community 10 - "Structures.java"
Cohesion: 0.11
Nodes (3): BlockEntity, Schem, Structures

### Community 12 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 16 - "ColumnType"
Cohesion: 0.14
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 17 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 23 - "Gui"
Cohesion: 0.15
Nodes (4): Gui, GuiClick, Nav, Theme

### Community 25 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 26 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 27 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 28 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 29 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.17
Nodes (3): Players, Snapshot, Sounds

### Community 34 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 41 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 47 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 50 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 62 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 312 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `Scheduler`, `Listener`, `Arena`, `Repository.java`, `.end`, `Team`, `Builder`, `Phase`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.058385093167701865 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Npcs.java`, `Scheduler`, `Region`, `Gui.java`, `Listener`, `net.minecraft.server.level.ServerLevel`, `Cuboid`, `Area`, `Arena`, `Repository.java`, `.orient`, `Hologram`, `Team`, `map`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.05311676909569798 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `java.sql.Connection`, `Repository`, `Repository.java`, `ColumnType`, `DatabaseType`, `Database.java`, `map`, `Migration`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05920745920745921 - nodes in this community are weakly interconnected._
