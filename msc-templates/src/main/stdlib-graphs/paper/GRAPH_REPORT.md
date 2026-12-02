
## Corpus Check
- 80 files · ~39,769 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1516 nodes · 3411 edges · 68 communities (22 shown, 46 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 204 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- MongoRepository.java
- .plugin
- Cmd
- Codec
- Database
- DatabaseType
- Datapack
- Cache
- Hologram
- Text.java
- CommandTree
- Vec3
- Sidebar
- ItemBuilder
- Definition
- list
- Economy
- org.bukkit.entity.Player
- org.bukkit.inventory.ItemStack
- org.bukkit.Location
- org.bukkit.event.EventHandler
- Repository
- Format
- Query
- Team
- Store
- LootTable
- Bar
- Json.java
- Override
- Game
- Permissions
- Row
- Listener
- Region
- DatabaseConfig
- PlayerData
- PaperPermissions
- EventBus
- Scheduler
- Builder
- Cuboid
- Schem
- GroupEdit
- .end
- .mm
- Leaderboard
- Players
- Randoms
- Sequence
- Builder
- .apply
- Sounds.java
- Listener
- Refreshers
- RateLimiter
- Phase
- Scheduler.Task

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 88 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Permissions` - 33 edges
6. `Gui` - 32 edges
7. `Listener` - 32 edges
8. `Datapack` - 31 edges
9. `Shapes` - 29 edges
10. `Scheduler` - 28 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Listener` --implements--> `Listener`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `PaperPermissions` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperPermissions.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java

## Import Cycles
- None detected.

## Communities (68 total, 46 thin omitted)

### Community 0 - "MongoRepository.java"
Cohesion: 0.05
Nodes (9): Id, Indexed, Length, Messenger, Messenger, Subscription, Mongo, Store<> (+1 more)

### Community 1 - ".plugin"
Cohesion: 0.06
Nodes (12): Dialogue, Builder, Choice, Page, Npcs, Clicks, PaperScheduler, Task (+4 more)

### Community 2 - "Cmd"
Cohesion: 0.05
Nodes (7): Messages, Cooldowns, Cmd, BasicCommand, Ctx, Fail, Lang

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
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 7 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 8 - "Hologram"
Cohesion: 0.08
Nodes (4): ChunkHolds, Hologram, Chunk, Recipes

### Community 10 - "CommandTree"
Cohesion: 0.09
Nodes (4): CommandTree, Ctx, Fail, Source

### Community 12 - "Sidebar"
Cohesion: 0.10
Nodes (4): Boards, Shown, Nametags, Sidebar

### Community 15 - "Definition"
Cohesion: 0.11
Nodes (3): CustomItems, Definition, Listener

### Community 18 - "Economy"
Cohesion: 0.14
Nodes (4): Economy, Account, VaultBridge, Handler

### Community 20 - "org.bukkit.inventory.ItemStack"
Cohesion: 0.16
Nodes (4): Gui, Click, Nav, Theme

### Community 28 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 33 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 39 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 43 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 44 - "Scheduler"
Cohesion: 0.19
Nodes (3): Scheduler, Task, Teleports

### Community 49 - "Schem"
Cohesion: 0.25
Nodes (3): Schem, BlockEntity, Structures

### Community 51 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 65 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 312 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **46 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Listener`, `Region`, `map`, `Builder`, `Cuboid`, `.orient`, `list`, `org.bukkit.Location`, `Team`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `MongoRepository.java` be split into smaller, more focused modules?**
  _Cohesion score 0.050721954831543875 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Store` to `MongoRepository.java`, `Override`, `Codec`, `Permissions`, `DatabaseType`, `Text.java`, `PlayerData`, `GroupEdit`, `Redis.java`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Should `.plugin` be split into smaller, more focused modules?**
  _Cohesion score 0.05924920850293985 - nodes in this community are weakly interconnected._
- **Why does `Datapack` connect `Datapack` to `Format`, `Hologram`, `Structures.java`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.05081585081585081 - nodes in this community are weakly interconnected._
