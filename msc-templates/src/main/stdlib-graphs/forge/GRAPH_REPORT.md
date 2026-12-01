
## Corpus Check
- 79 files · ~37,896 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1422 nodes · 3190 edges · 71 communities (23 shown, 48 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Area
- Bar
- Datapack
- Gui
- DatabaseType
- Format
- Cache
- Vec3
- net.minecraft.network.chat.Component
- net.minecraft.server.level.ServerPlayer
- Hologram
- Structures.java
- Repository.java
- Team
- Database
- Query
- TickScheduler
- Game
- list
- MongoRepository
- net.minecraft.world.item.ItemStack
- Codec
- LootTable
- Dialogue
- Override
- Mongo
- Sidebar.java
- Repository
- Row
- Region
- Npcs.java
- DatabaseConfig
- net.minecraft.server.level.ServerLevel
- java.sql.Connection
- .update
- Cuboid
- Override
- Bar
- net.minecraft.world.entity.player.Player
- Arena
- Redis
- Messages
- EventBus
- Messenger
- Scheduler
- Leaderboard
- Listener
- Nametags.java
- forge/Sounds.java
- Sequence
- Builder
- Randoms
- Matchmaker
- .apply
- Reason
- Prompt
- Phase
- RateLimiter
- Locations.java
- .warmup
- Scheduler.Task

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
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Hooks.java → src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/TickScheduler.java
- `Npcs` --references--> `Dialogue`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/Npcs.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/npc/Dialogue.java

## Import Cycles
- None detected.

## Communities (71 total, 48 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Area"
Cohesion: 0.06
Nodes (4): Hooks, Area, Regions, Stdlib

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 5 - "Gui"
Cohesion: 0.09
Nodes (7): Gui, GuiClick, Nav, Theme, GuiLayout, Job, Refreshers

### Community 6 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 7 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 8 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 12 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.11
Nodes (3): Feedback, Players, Snapshot

### Community 14 - "Structures.java"
Cohesion: 0.11
Nodes (3): Structures, BlockEntity, Schem

### Community 17 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 25 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 26 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 27 - "Dialogue"
Cohesion: 0.22
Nodes (4): Builder, Choice, Dialogue, Page

### Community 28 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 34 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 38 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 41 - "Override"
Cohesion: 0.22
Nodes (3): JedisPubSub, Messenger, Store<>

### Community 47 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 48 - "Messenger"
Cohesion: 0.23
Nodes (3): Messenger, Messenger, Subscription

### Community 62 - "Reason"
Cohesion: 0.29
Nodes (6): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result

### Community 64 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 311 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Locations.java`, `Npcs.java`, `Area`, `net.minecraft.server.level.ServerLevel`, `.warmup`, `.lerp`, `Cuboid`, `Region`, `map`, `Arena`, `Hologram`, `Team`, `Listener`, `list`, `.orient`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.05754527162977867 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `Row`, `DatabaseType`, `.update`, `Format`, `Repository.java`, `Database`, `Query`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Phase`, `map`, `Arena`, `Team`, `Scheduler`, `Listener`, `Builder`, `Matchmaker`, `Reason`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `Area` be split into smaller, more focused modules?**
  _Cohesion score 0.06120218579234973 - nodes in this community are weakly interconnected._
