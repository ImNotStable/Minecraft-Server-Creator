
## Corpus Check
- 74 files · ~33,261 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1309 nodes · 2906 edges · 64 communities (22 shown, 42 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 192 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Scheduler
- Bar
- MongoRepository
- Datapack
- DatabaseType
- Format
- Cache
- Vec3
- Hooks
- Redis
- Json.java
- Database
- Area
- Query
- net.minecraft.world.item.ItemStack
- Dialogue
- Codec
- Override
- LootTable
- list
- Gui.java
- Hologram
- net.minecraft.server.level.ServerPlayer
- Repository
- Row
- Gui
- Listener
- DatabaseConfig
- java.sql.Connection
- Sidebar
- .update
- Arena
- Game
- Cuboid
- net.minecraft.network.chat.Component
- .end
- Team
- Messages
- EventBus
- Leaderboard
- Npcs.java
- Override
- forge/Feedback.java
- Menu
- Builder
- Randoms
- .apply
- .phase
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

## Communities (64 total, 42 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Scheduler"
Cohesion: 0.06
Nodes (11): ParticleEffect, Pending, Prompt, Teleports, Entry, TickScheduler, Scheduler, Task (+3 more)

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 6 - "DatabaseType"
Cohesion: 0.08
Nodes (18): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+10 more)

### Community 8 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 11 - "Hooks"
Cohesion: 0.11
Nodes (3): CustomItems, Hooks, Stdlib

### Community 12 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 14 - "Database"
Cohesion: 0.13
Nodes (3): Database, PoolStats, RowMapper

### Community 15 - "Area"
Cohesion: 0.17
Nodes (3): Area, Regions, Region

### Community 18 - "Dialogue"
Cohesion: 0.20
Nodes (4): Builder, Choice, Dialogue, Page

### Community 19 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 20 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 21 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 30 - "Gui"
Cohesion: 0.23
Nodes (4): Gui, GuiClick, Nav, Theme

### Community 33 - "java.sql.Connection"
Cohesion: 0.23
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 40 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 43 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 59 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 283 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **42 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `Scheduler`, `Arena`, `Cuboid`, `map`, `.addScore`, `Npcs.java`, `Area`, `Override`, `list`, `.orient`, `Hologram`, `Locations.java`, `.lerp`, `Listener`?**
  _High betweenness centrality (0.158) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.059676044330775786 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `DatabaseType`, `map`, `Redis`, `Codec`, `Override`, `MongoRepository.java`, `Redis.java`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05920745920745921 - nodes in this community are weakly interconnected._
- **Why does `Repository` connect `Repository` to `.update`, `DatabaseType`, `map`, `Format`, `Json.java`, `Database`, `Query`, `Row`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.05501165501165501 - nodes in this community are weakly interconnected._
