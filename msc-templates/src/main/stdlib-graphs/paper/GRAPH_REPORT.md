
## Corpus Check
- 80 files · ~39,669 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1508 nodes · 3389 edges · 72 communities (24 shown, 48 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 204 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- MongoRepository
- .plugin
- Codec
- Database
- org.bukkit.inventory.ItemStack
- Cache
- CommandTree
- Hologram
- Economy
- Vec3
- ItemBuilder
- Datapack
- Definition
- Redis.java
- ColumnType
- Team
- list
- Area
- DatabaseType
- Format
- org.bukkit.event.EventHandler
- Dialogue
- net.kyori.adventure.text.Component
- org.bukkit.Location
- org.bukkit.entity.Player
- Query
- Cmd.java
- LootTable
- Text.java
- Bar
- Messages
- Override
- Schem
- Row
- Repository
- Listener
- Ctx
- EventBus
- Game
- Builder
- Cuboid
- .end
- Cmd
- .mm
- Scheduler
- Leaderboard
- Override
- Cooldowns
- Randoms
- Sequence
- Builder
- BasicCommand
- Sounds.java
- Config
- Migration
- Refreshers
- RateLimiter
- Phase
- Scheduler.Task
- org.bukkit.event.player.PlayerInteractEntityEvent
- Teleports.java

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 88 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Permissions` - 33 edges
6. `Gui` - 32 edges
7. `Datapack` - 31 edges
8. `Shapes` - 29 edges
9. `Scheduler` - 28 edges
10. `Listener` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Cmd` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Listener` --implements--> `Listener`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java

## Import Cycles
- None detected.

## Communities (72 total, 48 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (8): Store, WriteBehind, Permissions, Group, GroupEdit, User, PlayerData, Hooks

### Community 1 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 2 - ".plugin"
Cohesion: 0.07
Nodes (8): PaperPermissions, Hooks, PaperScheduler, Task, Prompt, Listener, Pending, Stdlib

### Community 3 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 4 - "Database"
Cohesion: 0.08
Nodes (6): Database, DatabaseException, PoolStats, RowMapper, SqlFunction, Schema

### Community 5 - "org.bukkit.inventory.ItemStack"
Cohesion: 0.11
Nodes (5): Gui, Click, Listener, Nav, Theme

### Community 6 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 7 - "CommandTree"
Cohesion: 0.09
Nodes (4): CommandTree, Ctx, Fail, Source

### Community 8 - "Hologram"
Cohesion: 0.08
Nodes (4): ChunkHolds, Hologram, Chunk, Recipes

### Community 9 - "Economy"
Cohesion: 0.12
Nodes (4): Economy, Account, VaultBridge, Handler

### Community 13 - "Definition"
Cohesion: 0.11
Nodes (3): CustomItems, Definition, Listener

### Community 15 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 18 - "Area"
Cohesion: 0.10
Nodes (3): Region, Regions, Area

### Community 19 - "DatabaseType"
Cohesion: 0.09
Nodes (8): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE, PaperDatabase

### Community 21 - "Format"
Cohesion: 0.12
Nodes (4): Id, Indexed, Length, Format

### Community 23 - "Dialogue"
Cohesion: 0.17
Nodes (5): Dialogue, Builder, Choice, Page, Npcs

### Community 24 - "net.kyori.adventure.text.Component"
Cohesion: 0.14
Nodes (3): Boards, Shown, Sidebar

### Community 26 - "org.bukkit.entity.Player"
Cohesion: 0.15
Nodes (3): Nametags, Players, Snapshot

### Community 29 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 34 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 38 - "Schem"
Cohesion: 0.21
Nodes (3): Schem, BlockEntity, Structures

### Community 44 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 48 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 67 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 313 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `.lerp`, `Listener`, `Builder`, `Cuboid`, `Team`, `list`, `Area`, `Override`, `org.bukkit.Location`, `.orient`, `Builder`, `uuid`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05251141552511415 - nodes in this community are weakly interconnected._
- **Why does `Scheduler` connect `Scheduler` to `Bar`, `Refreshers`, `.plugin`, `MongoRepository.java`, `Teleports.java`, `Game`, `Builder`, `list`, `org.bukkit.Location`, `Sequence`, `Cmd.java`, `uuid`, `Text.java`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06429070580013976 - nodes in this community are weakly interconnected._
- **Why does `Datapack` connect `Datapack` to `Hologram`, `Structures.java`, `Cmd.java`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `.plugin` be split into smaller, more focused modules?**
  _Cohesion score 0.06708595387840671 - nodes in this community are weakly interconnected._
