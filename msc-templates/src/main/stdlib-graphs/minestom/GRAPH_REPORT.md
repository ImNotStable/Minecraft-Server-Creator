
## Corpus Check
- 72 files · ~34,081 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1268 nodes · 2810 edges · 50 communities (21 shown, 29 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 180 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- net.minestom.server.entity.Player
- Scheduler
- Permissions
- Gui
- CommandTree
- MongoRepository
- net.minestom.server.instance.Instance
- net.kyori.adventure.audience.Audience
- DatabaseType
- Format
- Datapack
- Cache
- Vec3
- Redis
- list
- Database
- Query
- Json.java
- Repository
- Codec
- Override
- LootTable
- Text.java
- Game
- Team
- Row
- Region
- DatabaseConfig
- Arena
- Cuboid
- Economy
- EventBus
- .end
- Leaderboard
- Schem
- Listener
- java.sql.Connection
- Builder
- Randoms
- Locations.java
- Phase
- RateLimiter

## Hub nodes (most connected - your core abstractions)
1. `Vec3` - 85 edges
2. `Game` - 46 edges
3. `Database` - 41 edges
4. `Repository` - 41 edges
5. `Permissions` - 33 edges
6. `Shapes` - 29 edges
7. `Datapack` - 28 edges
8. `Scheduler` - 27 edges
9. `Store` - 26 edges
10. `Gui` - 23 edges

## Surprising Connections (you probably didn't know these)
- `Cmd` --references--> `Permissions`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Cmd.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/perm/Permissions.java
- `Definition` --references--> `Cooldowns`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/CustomItems.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/time/Cooldowns.java
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java
- `Area` --references--> `Region`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Regions.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Region.java
- `Field` --references--> `ColumnType`  [EXTRACTED]
  src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/Repository.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/db/ColumnType.java

## Import Cycles
- None detected.

## Communities (50 total, 29 thin omitted)

### Community 0 - "net.minestom.server.entity.Player"
Cohesion: 0.05
Nodes (10): Builder, Choice, Dialogue, Page, Hologram, Nametags, Npcs, Players (+2 more)

### Community 1 - "Scheduler"
Cohesion: 0.05
Nodes (12): Scheduler, Task, Sequence, Scheduler.Task, Step, Boards, Shown, MinestomScheduler (+4 more)

### Community 2 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 3 - "Gui"
Cohesion: 0.06
Nodes (8): CustomItems, Definition, Gui, GuiClick, Menu, Nav, Theme, ItemBuilder

### Community 4 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 5 - "MongoRepository"
Cohesion: 0.07
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 6 - "net.minestom.server.instance.Instance"
Cohesion: 0.07
Nodes (5): ParticleEffect, Area, Regions, Schem, Structures

### Community 7 - "net.kyori.adventure.audience.Audience"
Cohesion: 0.07
Nodes (5): Messages, Bar, Feedback, Sounds, Lang

### Community 8 - "DatabaseType"
Cohesion: 0.07
Nodes (20): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+12 more)

### Community 9 - "Format"
Cohesion: 0.08
Nodes (5): Id, Indexed, Length, Durations, Format

### Community 10 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 11 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 14 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 16 - "Database"
Cohesion: 0.14
Nodes (5): Database, DatabaseException, PoolStats, RowMapper, SqlFunction

### Community 20 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 21 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 22 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 29 - "Region"
Cohesion: 0.17
Nodes (3): Region, Region, Region

### Community 35 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 36 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 47 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 272 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **29 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Repository` connect `Repository` to `Economy`, `DatabaseType`, `Format`, `Database`, `Query`, `Json.java`, `Repository.java`, `Row`?**
  _High betweenness centrality (0.133) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `net.minestom.server.entity.Player` be split into smaller, more focused modules?**
  _Cohesion score 0.05052631578947368 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Arena`, `Cuboid`, `net.minestom.server.instance.Instance`, `.join`, `.orient`, `Locations.java`, `.lerp`, `Team`, `linkedhashmap`, `Region`, `Gui.java`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **Should `Scheduler` be split into smaller, more focused modules?**
  _Cohesion score 0.051759834368530024 - nodes in this community are weakly interconnected._
- **Why does `Game` connect `Game` to `Arena`, `Scheduler`, `.end`, `Listener`, `.join`, `Builder`, `Phase`, `Team`, `Gui.java`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.061018437225636525 - nodes in this community are weakly interconnected._
