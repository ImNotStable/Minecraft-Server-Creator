
## Corpus Check
- 79 files · ~37,866 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1422 nodes · 3189 edges · 63 communities (23 shown, 40 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Area
- Scheduler
- MongoRepository
- Bar
- ItemBuilder
- Datapack
- DatabaseType
- Dialogue
- Format
- Cache
- Vec3
- Hologram
- Structures.java
- Repository.java
- Gui
- Redis
- Team
- Database
- Query
- Game
- list
- Codec
- LootTable
- Override
- Sidebar.java
- net.minecraft.server.level.ServerPlayer
- Repository
- Row
- Region
- net.minecraft.world.item.ItemStack
- DatabaseConfig
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- Players.java
- net.minecraft.world.entity.player.Player
- .update
- Cuboid
- net.minecraft.network.chat.Component
- Arena
- Messages
- EventBus
- Leaderboard
- Listener
- Nametags.java
- Builder
- Refreshers
- Randoms
- Matchmaker
- .apply
- Reason
- Phase
- RateLimiter
- Locations.java

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 98 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Gui` - 39 edges
6. `Permissions` - 33 edges
7. `Datapack` - 30 edges
8. `Scheduler` - 30 edges
9. `Shapes` - 29 edges
10. `CommandTree` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Bar` --references--> `Task`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Hooks.java → src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/TickScheduler.java

## Import Cycles
- None detected.

## Communities (63 total, 40 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Area"
Cohesion: 0.06
Nodes (4): Hooks, Area, Regions, Stdlib

### Community 3 - "Scheduler"
Cohesion: 0.06
Nodes (10): Pending, Prompt, Teleports, Entry, TickScheduler, Scheduler, Task, Sequence (+2 more)

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 7 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 8 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 9 - "Dialogue"
Cohesion: 0.10
Nodes (5): Npcs, Builder, Choice, Dialogue, Page

### Community 10 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 11 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 15 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, BlockEntity, Schem

### Community 17 - "Gui"
Cohesion: 0.12
Nodes (5): Gui, GuiClick, Nav, Theme, GuiLayout

### Community 18 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 20 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 25 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 27 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 33 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 37 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 45 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 57 - "Reason"
Cohesion: 0.29
Nodes (6): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result

### Community 58 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 311 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Region`, `Area`, `Scheduler`, `net.minecraft.server.level.ServerLevel`, `Dialogue`, `Cuboid`, `Arena`, `map`, `Hologram`, `Listener`, `Team`, `.orient`, `list`, `Locations.java`, `.lerp`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05754527162977867 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `.update`, `DatabaseType`, `Format`, `Repository.java`, `Database`, `Query`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Scheduler`, `Arena`, `map`, `Listener`, `Team`, `Builder`, `Matchmaker`, `Reason`, `Phase`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `Area` be split into smaller, more focused modules?**
  _Cohesion score 0.06120218579234973 - nodes in this community are weakly interconnected._
