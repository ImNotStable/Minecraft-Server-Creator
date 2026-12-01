
## Corpus Check
- 71 files · ~32,456 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1250 nodes · 2761 edges · 53 communities (24 shown, 29 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 180 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Permissions
- net.minestom.server.entity.Player
- CommandTree
- net.minestom.server.instance.Instance
- MongoRepository
- Dialogue
- net.kyori.adventure.audience.Audience
- Database
- Datapack
- Cache
- Vec3
- Redis
- Scheduler
- Format
- Query
- Text.java
- .syncSchema
- Gui.java
- DatabaseType
- Codec
- Override
- LootTable
- Json.java
- Repository
- Game
- Team
- net.minestom.server.item.ItemStack
- list
- Row
- .update
- Region
- ItemBuilder
- Arena
- Cuboid
- .events
- EventBus
- .end
- Leaderboard
- ColumnType
- Listener
- Id.java
- Builder
- Randoms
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
- `MinestomScheduler` --implements--> `Scheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/sched/Scheduler.java
- `Stdlib` --references--> `MinestomScheduler`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/Stdlib.java → src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/MinestomScheduler.java
- `ParticleEffect` --references--> `Vec3`  [EXTRACTED]
  src/msc-stdlib-minestom/io/github/imnotstable/msc/stdlib/minestom/ParticleEffect.java → src/msc-stdlib/io/github/imnotstable/msc/stdlib/geom/Vec3.java

## Import Cycles
- None detected.

## Communities (53 total, 29 thin omitted)

### Community 0 - "Permissions"
Cohesion: 0.06
Nodes (7): Store, WriteBehind, Group, GroupEdit, Permissions, User, PlayerData

### Community 1 - "net.minestom.server.entity.Player"
Cohesion: 0.06
Nodes (9): Boards, Shown, MinestomScheduler, Task, Nametags, Players, Pending, Prompt (+1 more)

### Community 2 - "CommandTree"
Cohesion: 0.06
Nodes (7): CommandTree, Ctx, Fail, Source, Cooldowns, Cmd, CommandTree.Source

### Community 3 - "net.minestom.server.instance.Instance"
Cohesion: 0.06
Nodes (6): Locations, ParticleEffect, Area, Regions, Schem, Structures

### Community 4 - "MongoRepository"
Cohesion: 0.06
Nodes (6): Messenger, Messenger, Subscription, Mongo, Store<>, MongoRepository

### Community 5 - "Dialogue"
Cohesion: 0.07
Nodes (6): Builder, Choice, Dialogue, Page, Hologram, Npcs

### Community 6 - "net.kyori.adventure.audience.Audience"
Cohesion: 0.07
Nodes (5): Messages, Bar, Feedback, Sounds, Lang

### Community 7 - "Database"
Cohesion: 0.10
Nodes (6): Database, DatabaseException, PoolStats, RowMapper, SqlFunction, Schema

### Community 8 - "Datapack"
Cohesion: 0.10
Nodes (3): Config, Validated, Datapack

### Community 9 - "Cache"
Cohesion: 0.10
Nodes (10): Builder, Cache, Cause, EXPIRED, INVALIDATED, REPLACED, SIZE, Entry (+2 more)

### Community 11 - "Redis"
Cohesion: 0.12
Nodes (5): Lock, Redis, JedisPubSub, Messenger, Store<>

### Community 13 - "Scheduler"
Cohesion: 0.12
Nodes (5): Scheduler, Task, Sequence, Scheduler.Task, Step

### Community 18 - ".syncSchema"
Cohesion: 0.16
Nodes (4): Change, Migration, Col, Table

### Community 20 - "Gui.java"
Cohesion: 0.16
Nodes (5): Gui, GuiClick, Menu, Nav, Theme

### Community 21 - "DatabaseType"
Cohesion: 0.11
Nodes (7): DatabaseConfig, DatabaseType, H2, MARIADB, MYSQL, POSTGRESQL, SQLITE

### Community 22 - "Codec"
Cohesion: 0.17
Nodes (3): Codec, Codec<>, FileStore

### Community 23 - "Override"
Cohesion: 0.15
Nodes (3): Store<>, Store<>, Store<>

### Community 24 - "LootTable"
Cohesion: 0.19
Nodes (7): Builder, Context, Drop, Entry, LootTable, Pool, PoolBuilder

### Community 34 - "Region"
Cohesion: 0.17
Nodes (3): Region, Region, Region

### Community 40 - "EventBus"
Cohesion: 0.21
Nodes (5): Cancellable, CancellableEvent, EventBus, Handler, Subscription

### Community 41 - ".end"
Cohesion: 0.21
Nodes (7): Reason, LAST_STANDING, SCORE, STOPPED, TIME, Result, Winner

### Community 43 - "ColumnType"
Cohesion: 0.18
Nodes (10): ColumnType, BOOLEAN, BYTES, DOUBLE, INSTANT, INT, LONG, STRING (+2 more)

### Community 45 - "Id.java"
Cohesion: 0.47
Nodes (3): Id, Indexed, Length

### Community 51 - "Phase"
Cohesion: 0.33
Nodes (5): Phase, ENDING, RUNNING, STARTING, WAITING

## Knowledge Gaps
- **26 isolated node(s):** `EXPIRED`, `SIZE`, `REPLACED`, `INVALIDATED`, `STRING` (+21 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 270 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **29 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Repository` connect `Repository` to `Row`, `.update`, `Database`, `Query`, `.syncSchema`, `MongoRepository.java`, `Json.java`?**
  _High betweenness centrality (0.129) - this node is a cross-community bridge._
- **What connects `EXPIRED`, `SIZE`, `REPLACED` to the rest of the system?**
  _26 weakly-connected nodes found - possible missing edges._
- **Should `Permissions` be split into smaller, more focused modules?**
  _Cohesion score 0.06241519674355495 - nodes in this community are weakly interconnected._
- **Why does `Vec3` connect `Vec3` to `Region`, `net.minestom.server.instance.Instance`, `Arena`, `Cuboid`, `uuid`, `Dialogue`, `.join`, `map`, `.lerp`, `.orient`, `Team`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **Should `net.minestom.server.entity.Player` be split into smaller, more focused modules?**
  _Cohesion score 0.060451977401129946 - nodes in this community are weakly interconnected._
- **Why does `Store` connect `Permissions` to `MongoRepository`, `uuid`, `Redis`, `map`, `.syncSchema`, `MongoRepository.java`, `Codec`, `Override`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `CommandTree` be split into smaller, more focused modules?**
  _Cohesion score 0.05902980713033314 - nodes in this community are weakly interconnected._
