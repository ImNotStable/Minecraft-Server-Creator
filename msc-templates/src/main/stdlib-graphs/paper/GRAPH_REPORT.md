
## Corpus Check
- 79 files · ~38,207 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1416 nodes · 3164 edges · 62 communities (27 shown, 35 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 182 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- org.bukkit.event.EventHandler
- Cmd
- MongoRepository
- org.bukkit.Location
- DatabaseType
- Database
- Datapack
- Scheduler
- .mm
- Format
- Cache
- Vec3
- CommandTree
- Redis
- Economy
- .plugin
- Gui
- Repository
- Query
- ItemBuilder
- Text.java
- list
- Codec
- Override
- LootTable
- Dialogue
- org.bukkit.entity.Player
- DatabaseConfig
- Json.java
- Schem
- Row
- Region
- net.kyori.adventure.text.Component
- Arena
- Game
- Cuboid
- Team
- org.bukkit.inventory.ItemStack
- EventBus
- .end
- Leaderboard
- Definition
- Npcs
- Click
- Builder
- Listener
- Prompt
- Nametags.java
- Randoms
- Matchmaker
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
9. `Scheduler` - 28 edges
10. `Store` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Shown` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Shown` --references--> `Sidebar`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Boards.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Sidebar.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Gui.java → src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/PaperScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-paper/io/github/imnotstable/msc/stdlib/paper/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (62 total, 35 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (9): Store, WriteBehind, Group, GroupEdit, Permissions, User, Hooks, PaperPermissions (+1 more)

### Community 1 - "org.bukkit.event.EventHandler"
Cohesion: 0.06
Nodes (6): Listener, Hooks, Listener, Area, Regions, Listener

### Community 2 - "Cmd"
Cohesion: 0.06
Nodes (7): Messages, Cooldowns, Cmd, BasicCommand, Ctx, Fail, Lang

### Community 3 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 4 - "org.bukkit.Location"
Cohesion: 0.06
Nodes (3): Hologram, Locations, ParticleEffect

### Community 5 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 6 - "Database"
Cohesion: 0.09
Nodes (6): Database, DatabaseException, PoolStats, RowMapper, SqlFunction, Schema

### Community 7 - "Datapack"
Cohesion: 0.09
Nodes (4): Config, Validated, Datapack, Recipes

### Community 8 - "Scheduler"
Cohesion: 0.08
Nodes (8): Scheduler, Task, Sequence, Scheduler.Task, Step, Job, Refreshers, Teleports

### Community 9 - ".mm"
Cohesion: 0.10
Nodes (3): Bar, Feedback, Sounds

### Community 10 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 11 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 13 - "CommandTree"
Cohesion: 0.11
Nodes (4): CommandTree, Ctx, Fail, Source

### Community 16 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 17 - "Economy"
Cohesion: 0.14
Nodes (4): Account, Economy, Handler, VaultBridge

### Community 18 - ".plugin"
Cohesion: 0.15
Nodes (3): PaperScheduler, Task, Stdlib

### Community 19 - "Gui"
Cohesion: 0.12
Nodes (3): Gui, Nav, Theme

### Community 26 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 27 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 28 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 29 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 30 - "org.bukkit.entity.Player"
Cohesion: 0.18
Nodes (4): Boards, Shown, Players, Snapshot

### Community 33 - "Schem"
Cohesion: 0.21
Nodes (3): BlockEntity, Schem, Structures

### Community 35 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 44 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 45 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 59 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 302 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **35 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Game` connect `Game` to `Gui.java`, `Arena`, `Scheduler`, `Team`, `.end`, `Builder`, `Listener`, `.addScore`, `Matchmaker`, `Phase`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05473684210526316 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Json.java`, `Row`, `DatabaseType`, `Database`, `Format`, `Economy`, `Query`, `MongoRepository.java`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Should `org.bukkit.event.EventHandler` be split into smaller, more focused modules?**
  _Cohesion score 0.06448087431693988 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Region`, `org.bukkit.Location`, `Gui.java`, `Cmd.java`, `Arena`, `Cuboid`, `map`, `Listener`, `.addScore`, `.orient`, `.lerp`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Should `Cmd` be split into smaller, more focused modules?**
  _Cohesion score 0.055191256830601096 - nodes in this community are weakly interconnected._
