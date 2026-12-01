
## Corpus Check
- 75 files · ~33,830 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1324 nodes · 2960 edges · 64 communities (23 shown, 41 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 192 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Hooks
- Bar
- MongoRepository
- DatabaseType
- Datapack
- Gui
- Format
- Cache
- Vec3
- net.minecraft.world.item.ItemStack
- net.minecraft.server.level.ServerPlayer
- Redis
- Database
- Redis.java
- TickScheduler
- Dialogue
- Query
- list
- net.minecraft.network.chat.Component
- Codec
- Override
- LootTable
- Repository
- Hologram
- Row
- java.sql.Connection
- Listener
- Region
- net.minecraft.server.level.ServerLevel
- Arena
- Game
- Cuboid
- .update
- .end
- Team
- Players
- Messages
- EventBus
- Scheduler
- Leaderboard
- DatabaseConfig
- Nametags.java
- Sequence
- Builder
- forge/Sounds.java
- Randoms
- .phase
- Prompt
- RateLimiter
- Locations.java
- .warmup
- Scheduler.Task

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
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-forge/io/github/imnotstable/msc/stdlib/forge/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java

## Import Cycles
- None detected.

## Communities (64 total, 41 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): PlayerData, Store, WriteBehind, Group, GroupEdit, Permissions, User

### Community 1 - "CommandTree"
Cohesion: 0.06
Nodes (7): Cmd, CommandTree.Source, CommandTree, Ctx, Fail, Source, Cooldowns

### Community 2 - "Hooks"
Cohesion: 0.06
Nodes (4): Hooks, Area, Regions, Stdlib

### Community 3 - "Bar"
Cohesion: 0.06
Nodes (4): Text, Bar, Feedback, Sounds

### Community 4 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 6 - "Datapack"
Cohesion: 0.08
Nodes (4): Recipes, Config, Validated, Datapack

### Community 7 - "Gui"
Cohesion: 0.11
Nodes (5): Gui, GuiClick, Menu, Nav, Theme

### Community 8 - "Format"
Cohesion: 0.09
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 12 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.12
Nodes (3): CustomItems, Definition, Feedback

### Community 13 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 14 - "Database"
Cohesion: 0.12
Nodes (3): Database, PoolStats, RowMapper

### Community 18 - "Dialogue"
Cohesion: 0.18
Nodes (5): Npcs, Builder, Choice, Dialogue, Page

### Community 22 - "net.minecraft.network.chat.Component"
Cohesion: 0.16
Nodes (3): Bar, Sidebar, State

### Community 23 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 24 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 25 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 29 - "java.sql.Connection"
Cohesion: 0.21
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 31 - "Region"
Cohesion: 0.17
Nodes (3): Region, Region, Region

### Community 39 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 43 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 57 - ".phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 283 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `net.minecraft.server.level.ServerLevel`, `Arena`, `Hooks`, `Cuboid`, `uuid`, `net.minecraft.server.level.ServerPlayer`, `.addScore`, `map`, `.orient`, `list`, `Listener`, `Hologram`, `Locations.java`, `.lerp`, `.warmup`, `Region`?**
  _High betweenness centrality (0.140) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.058385093167701865 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `DatabaseType`, `uuid`, `Redis`, `Redis.java`, `map`, `MongoRepository.java`, `Codec`, `Override`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.06009615384615385 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Arena`, `uuid`, `.end`, `Team`, `.addScore`, `Scheduler`, `Builder`, `.phase`, `Listener`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `Hooks` be split into smaller, more focused modules?**
  _Cohesion score 0.06233766233766234 - nodes in this community are weakly interconnected._
