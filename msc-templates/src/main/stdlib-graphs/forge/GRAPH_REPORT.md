
## Corpus Check
- 76 files · ~35,192 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1339 nodes · 2993 edges · 61 communities (23 shown, 38 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 192 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Scheduler
- Hooks
- MongoRepository
- Bar
- Datapack
- Vec3
- DatabaseType
- Cache
- Gui
- Redis
- list
- net.minecraft.server.level.ServerPlayer
- net.minecraft.network.chat.Component
- Team
- Gui.java
- Database
- Query
- Format
- Game
- Codec
- Override
- LootTable
- net.minecraft.world.item.ItemStack
- Dialogue
- Json.java
- Hologram
- Repository
- Row
- DatabaseConfig
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- .update
- Cuboid
- Arena
- Region
- Players
- Messages
- EventBus
- Leaderboard
- Schem
- Listener
- Id.java
- Nametags.java
- Sidebar
- Builder
- Randoms
- Matchmaker
- .apply
- Reason
- Phase
- RateLimiter
- Locations.java

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 96 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 33 edges
6. `Datapack` - 30 edges
7. `Shapes` - 29 edges
8. `Scheduler` - 27 edges
9. `Gui` - 26 edges
10. `CommandTree` - 26 edges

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

## Communities (61 total, 38 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Scheduler"
Cohesion: 0.06
Nodes (10): Pending, Prompt, Teleports, Entry, TickScheduler, Scheduler, Task, Sequence (+2 more)

### Community 3 - "Hooks"
Cohesion: 0.06
Nodes (4): Hooks, Area, Regions, Stdlib

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 6 - "Datapack"
Cohesion: 0.09
Nodes (4): Recipes, Config, Validated, Datapack

### Community 8 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "Gui"
Cohesion: 0.13
Nodes (5): Gui, GuiClick, Menu, Nav, Theme

### Community 12 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 15 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.15
Nodes (3): CustomItems, Definition, Npcs

### Community 19 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 24 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 25 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 28 - "Dialogue"
Cohesion: 0.22
Nodes (4): Builder, Choice, Dialogue, Page

### Community 35 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 39 - "Region"
Cohesion: 0.19
Nodes (3): Region, Region, Region

### Community 42 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 47 - "Id.java"
Cohesion: 0.47
Nodes (3): Id, Indexed, Length

### Community 57 - "Reason"
Cohesion: 0.29
Nodes (6): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result

### Community 58 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 286 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **38 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `net.minecraft.server.level.ServerLevel`, `Hooks`, `Scheduler`, `Cuboid`, `Arena`, `Region`, `list`, `map`, `net.minecraft.server.level.ServerPlayer`, `Listener`, `Team`, `.orient`, `Locations.java`, `Hologram`?**
  _High betweenness centrality (0.144) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.058385093167701865 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `DatabaseType`, `Redis`, `map`, `Codec`, `Override`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06009615384615385 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Scheduler`, `Arena`, `list`, `Listener`, `Team`, `Builder`, `Matchmaker`, `Reason`, `Phase`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.062310949788263764 - nodes in this community are weakly interconnected._
