
## Corpus Check
- 79 files · ~37,908 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1425 nodes · 3191 edges · 77 communities (21 shown, 56 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- CommandTree
- MongoRepository
- Datapack
- DatabaseType
- Cache
- Vec3
- Task
- Structures.java
- Redis
- Format
- Hooks
- Hologram
- Database
- Gui
- Area
- Query
- Team
- Dialogue
- net.minecraft.server.level.ServerPlayer
- net.minecraft.network.chat.Component
- Permissions
- Override
- LootTable
- list
- Json.java
- Scheduler
- net.minecraft.server.level.ServerLevel
- Codec
- Store
- Game
- Text.java
- Repository
- Row
- Listener
- Region
- GuiClick
- duration
- DatabaseConfig
- java.sql.Connection
- net.kyori.adventure.audience.Audience
- Players.java
- .update
- Cuboid
- Bar
- Bar
- GroupEdit
- Arena
- .end
- PlayerData
- EventBus
- Messages
- Leaderboard
- Sidebar
- net.minecraft.world.entity.Entity
- net.minecraft.world.item.ItemStack
- Nametags.java
- neoforge/Sounds.java
- Builder
- Refreshers
- Randoms
- ui/Sounds.java
- .apply
- Phase
- RateLimiter
- Codec<>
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
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Bar.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Gui` --references--> `Refreshers`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Gui.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/ui/Refreshers.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Hooks.java → src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/TickScheduler.java

## Import Cycles
- None detected.

## Communities (77 total, 56 thin omitted)

### Community 0 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 1 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 2 - "Datapack"
Cohesion: 0.08
Nodes (4): Config, Validated, Datapack, Recipes

### Community 3 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 4 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 6 - "Task"
Cohesion: 0.13
Nodes (5): Task, Pending, Prompt, Entry, TickScheduler

### Community 8 - "Structures.java"
Cohesion: 0.11
Nodes (3): BlockEntity, Schem, Structures

### Community 9 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 10 - "Format"
Cohesion: 0.11
Nodes (4): Id, Indexed, Length, Format

### Community 14 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 15 - "Gui"
Cohesion: 0.12
Nodes (3): GuiLayout, Gui, Theme

### Community 19 - "Dialogue"
Cohesion: 0.18
Nodes (5): Builder, Choice, Dialogue, Page, Npcs

### Community 20 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.15
Nodes (3): CustomItems, Definition, Feedback

### Community 23 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 24 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 28 - "Scheduler"
Cohesion: 0.16
Nodes (3): Scheduler, Sequence, Step

### Community 38 - "Region"
Cohesion: 0.15
Nodes (3): Region, Region, Region

### Community 43 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 53 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 55 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 72 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 314 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **56 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `.orient`, `Listener`, `Region`, `Gui.java`, `.lerp`, `map`, `Hologram`, `Cuboid`, `Area`, `Team`, `Arena`, `net.minecraft.world.entity.Entity`, `Npcs.java`, `net.minecraft.server.level.ServerLevel`?**
  _High betweenness centrality (0.116) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05874125874125874 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `DatabaseType`, `Row`, `Format`, `.update`, `Database`, `Query`, `MongoRepository.java`, `Json.java`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `MongoRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06458635703918723 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Builder`, `Listener`, `Task`, `Gui.java`, `Phase`, `Team`, `Arena`, `.end`, `Scheduler`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `Datapack` be split into smaller, more focused modules?**
  _Cohesion score 0.08305647840531562 - nodes in this community are weakly interconnected._
