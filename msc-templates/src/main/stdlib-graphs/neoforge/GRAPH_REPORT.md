
## Corpus Check
- 76 files · ~35,328 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1388 nodes · 3077 edges · 57 communities (25 shown, 32 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 201 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- CommandTree
- Scheduler
- Stdlib.java
- MongoRepository
- Bar
- Codec
- Datapack
- net.minecraft.network.chat.Component
- Cache
- Format
- net.minecraft.server.level.ServerPlayer
- Vec3
- Repository
- Database
- Cuboid
- ColumnType
- Redis.java
- net.minecraft.world.item.ItemStack
- DatabaseType
- java.util.random.RandomGenerator
- Query
- LootTable
- Dialogue
- Override
- Row
- Game
- Listener
- Hologram
- ParticleEffect
- EventBus
- Team
- Messages
- java.sql.Connection
- Menu
- .end
- Players.java
- Leaderboard
- Schem
- Nametags.java
- Sidebar
- Randoms
- Builder
- neoforge/Sounds.java
- Locations
- Migration
- RateLimiter
- Phase

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 99 edges
2. `Game` - 45 edges
3. `Database` - 43 edges
4. `Repository` - 40 edges
5. `Permissions` - 32 edges
6. `Datapack` - 31 edges
7. `CommandTree` - 29 edges
8. `Shapes` - 29 edges
9. `Gui` - 27 edges
10. `Store` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `Hooks` --references--> `TickScheduler`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Hooks.java → src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/TickScheduler.java
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java
- `Area` --references--> `Region`  [EXTRACTED]
  src/msc-stdlib-neoforge/io/github/imnotstable/msc/stdlib/neoforge/Regions.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Region.java

## Import Cycles
- None detected.

## Communities (57 total, 32 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.05
Nodes (7): Store, WriteBehind, Permissions, Group, GroupEdit, User, PlayerData

### Community 1 - "CommandTree"
Cohesion: 0.05
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 2 - "Scheduler"
Cohesion: 0.05
Nodes (11): Scheduler, Task, Sequence, Scheduler.Task, Step, Bar, Prompt, Pending (+3 more)

### Community 3 - "Stdlib.java"
Cohesion: 0.06
Nodes (4): Hooks, Regions, Area, Stdlib

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Bar"
Cohesion: 0.07
Nodes (4): Text, Bar, Feedback, Sounds

### Community 6 - "Codec"
Cohesion: 0.07
Nodes (8): Codec, Codec<>, FileStore, Redis, Lock, JedisPubSub, Messenger, Store<>

### Community 7 - "Datapack"
Cohesion: 0.08
Nodes (4): Config, Validated, Datapack, Recipes

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Cache, Builder, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 10 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 11 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.10
Nodes (3): CustomItems, Definition, Feedback

### Community 13 - "Repository"
Cohesion: 0.13
Nodes (4): Repository, Field, Economy, Account

### Community 14 - "Database"
Cohesion: 0.10
Nodes (3): Database, PoolStats, RowMapper

### Community 16 - "Cuboid"
Cohesion: 0.10
Nodes (3): Arena, Builder, Cuboid

### Community 17 - "ColumnType"
Cohesion: 0.13
Nodes (12): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+4 more)

### Community 20 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.15
Nodes (4): Gui, GuiClick, Nav, Theme

### Community 21 - "DatabaseType"
Cohesion: 0.10
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 22 - "java.util.random.RandomGenerator"
Cohesion: 0.13
Nodes (4): Region, Region, Region, WeightedRandom

### Community 25 - "LootTable"
Cohesion: 0.18
Nodes (7): LootTable, Builder, Context, Drop, Entry, Pool, PoolBuilder

### Community 26 - "Dialogue"
Cohesion: 0.20
Nodes (5): Dialogue, Builder, Choice, Page, Npcs

### Community 27 - "Override"
Cohesion: 0.16
Nodes (3): Store<>, Store<>, Store<>

### Community 33 - "EventBus"
Cohesion: 0.18
Nodes (5): EventBus, Cancellable, CancellableEvent, Handler, Subscription

### Community 38 - "java.sql.Connection"
Cohesion: 0.25
Nodes (3): DatabaseException, SqlFunction, Schema

### Community 40 - ".end"
Cohesion: 0.20
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 56 - "Phase"
Cohesion: 0.40
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 300 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **32 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vec3` connect `Vec3` to `ParticleEffect`, `Scheduler`, `.orient`, `Stdlib.java`, `net.minecraft.server.level.ServerPlayer`, `.addScore`, `list`, `Cuboid`, `map`, `Locations`, `java.util.random.RandomGenerator`, `Listener`, `Hologram`?**
  _High betweenness centrality (0.123) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.053208137715179966 - nodes in this community are weakly interconnected._
- **Why does `Database` connect `Database` to `Permissions`, `java.sql.Connection`, `Format`, `Repository`, `Database.java`, `list`, `ColumnType`, `DatabaseType`, `Migration`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05311871227364185 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Team`, `Scheduler`, `.end`, `.addScore`, `list`, `Cuboid`, `Builder`, `Phase`, `Listener`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.05093167701863354 - nodes in this community are weakly interconnected._
