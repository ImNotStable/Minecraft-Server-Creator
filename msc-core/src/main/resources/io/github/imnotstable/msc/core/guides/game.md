GAME GUIDE: how to know a game plays, not only that it compiles. Unit tests and test players inside the server prove pieces; a game is done only when a player_test bot has reached each of its objectives after the last code change. MSC measures; the objectives, the rules and every line of the game are yours. The craft sections below are questions to answer for your own game, not a game to copy.

CORE LOOP
- Write the loop in one sentence before any code: what the player does again and again, what it earns, and what that earning lets them do next. If a step gives nothing back, cut it or make it pay.
- One loop, finished and fun, beats three half built. Add a mechanic only when it changes a decision the player makes.
- Every mechanic answers: what does the player see, what can they do about it, and how do they know it worked.
- On Minestom, check that each mechanic your loop needs exists (damage, drops, pickup, hunger, mob AI): the project's CLAUDE.md lists what Minestom does not do for you.

WIN AND LOSE
- Say how a round ends: the win condition, the lose condition, and what happens when neither comes (a time limit, sudden death, a draw). A game that cannot end is a sandbox.
- A loss is quick, clear and cheap to retry: the player sees why they lost and is playing again within seconds, not walking back across the map.
- Make the end visible: who won, by what, and what they keep. Then a clean way into the next round or back to the lobby.
- A round's timers, listeners and worlds belong to the round: remove them when it ends or restarts.

FIRST MINUTE
- On join a player sees where they are, what the goal is and the first thing to do, without reading chat. Teach by a first task that cannot fail, then one that can.
- No dead time: waiting for players, a countdown or a respawn shows how long it lasts and gives something to look at or do.

PACING
- Difficulty rises: each stage, wave or round asks a little more (speed, count, precision, fewer resources), and a break follows a peak.
- Watch for idle stretches (long walks, empty waits, nothing to spend on) and dead ends (a state the player cannot win or leave). Shorten the first, give the second a way out.
- Rewards come often early and spread out later; each one is shown when it is earned, not only in a menu.
- Rounds have a target length; time several playthroughs and tune toward it. player_test ends with a time line (call length in wall-clock seconds and in server ticks, first sidebar, title and chat after the join, deaths): use it, after `until title "<round end>"`, to time rounds and the first minute; a round's length is its server ticks (20 a second), not the wall-clock seconds.

FEEDBACK
- Every action answers within a tick or two: a hit, a point, a pickup, a failed use. The ux guide (msc_status guide=ux) says how: sound, text, particles, the right channel.
- The player can always see the state that decides the game: score, lives, time left, what the others are doing when it matters.
- Interaction events fire once per hand (main, then off hand): check the hand before giving anything, adding a point or advancing a quest, or one click does it twice for a real player. The test bot sends one use, so player_test does not show it.

FAIRNESS
- The same rules for every player: the same start, kit and spawn safety; no position or join order that wins by itself.
- Losing comes from a choice or a miss the player could have avoided, never from hidden rules, random kills or lag. Randomness changes the situation, not the result.
- Decide the group sizes the game supports (solo, the smallest group, the largest) and what changes: teams, spawn count, arena size, the minimum to start. Say what happens when a player leaves mid round. Keep a leaving player's round under their UUID: a player who rejoins is a new Player object (on Minestom offline mode the UUID is the one the client sends: real clients and player_test send a stable one).
- Nothing a player can do breaks the game for others: spawn camping, leaving to dodge a loss, blocks placed or broken where they should not be.
- Use `Regions.define(name, ..., region)` with `onEnter` and `onLeave` for joining and leaving an arena or lobby. The callbacks fire within a tick of crossing the boundary, including by teleport. `onLeave` also fires for players inside when the area is removed.
- For lobby and spawn safety, use the area's `noPvp`, `noDamage` and `noBuild` to handle damage and block protection, with `bypass(permission)` for staff.

DECLARE OBJECTIVES FIRST
- Before writing game code, save what a player must be able to do: msc_status objectives= (with plan= in the same call if you save one), one line per objective, "name: check", in your game's own words. Add a "spawn: x,y,z [world]" line with where players start. A block, item or score objective counts only when the run changes it, so reset it before replaying (RESET BEFORE EACH PLAYTHROUGH).
- Pick the check that proves the objective, not the easiest one to pass:
  - region x,y,z x,y,z [world]: the bot stood in that box during the run (the finish of a parkour course, the boss arena, the shop).
  - block x,y,z id[props] [world]: a block is in that state after the run (lever[powered=true], a door opened, an altar lit).
  - item id: the bot carries the item after the run (the key, the quest reward).
  - score objective holder >=N (or <=, =, >, <): a scoreboard value after the run (Minestom has no scoreboard command: use seen there); holder @bot is the test player (wins, coins, round reached).
  - seen title|subtitle|chat|actionbar|sidebar|bossbar "text": the bot was shown that text there during the run (part of it, case-sensitive, colour codes ignored). Declare what the player is shown when they win or progress, in your game's words; it needs no scoreboard, works on Minestom and is never met before a run, so it needs no reset.
  - Start a check with a bot's name when one player must do it: "red wins: Ann: score wins @bot >=1". Without a name any bot of the run counts.
- Cover the whole loop: the first goal, each stage or level, the win, and the reward. A game with stages gets an objective per stage.
- msc_status builds=true lists every objective with its state.

PLAY IT
- player_test with the moves a player makes (walk, forward with jump, use, interact, click, /commands the game gives players). At the end of each run it says which objectives the bot reached and why the others were not.
- A game for several players: up to 8 bots stay joined; "Ann: walk 10,1,5" and "Bob: attack Ann" run in order, one bot at a time (nothing happens at once: a waiting bot stands frozen, so a PvP timing result may be the test, not your game), and join= adds bots.
- Earn each objective as a player would. A tp straight into the finish proves nothing: the walk check still reports a region no walkable path reaches from spawn.
- Use until, not wait, for anything on a timer: chat and title waits match cues received since that bot's previous until ended, or since the playtest began, so "until title Round 1" also counts a title that came during an earlier step. An earlier match reports the step and tick where the cue appeared. If no cue matches, the wait reports what the bot saw.
- Entities your game's code spawns at start (an NPC, armor stand, display, arena mob) need a loaded chunk: spawn them only in a chunk you keep loaded (a plugin chunk ticket on Paper, `forceload add`, the loader's forced chunk), and spawn them again on every start. On Fabric, NeoForge and Forge 26.x there are no spawn chunks, so spawning at `SERVER_STARTED` into an unloaded chunk does nothing and says nothing.
- On Minestom, keep the chunks a game uses loaded (`instance.loadChunk`, or hold the futures): tick code that reaches an unloaded chunk throws `NullPointerException: Unloaded chunk`.
- Fights: an attack lands at once; put wait 13 (a sword's full recharge; on Minestom only if your game adds a cooldown) between swings so mobs move and hit back as they would against a player.
- A bot in until does nothing else: in a fight, alternate attack and wait, and use until only once the fight is over (the cue still counts, since until matches cues heard since the previous until).
- server_wait, not polling; world_entities shows mobs and items; server_command "tick sprint 600" skips waits (not on Minestom).
- The dev world is superflat, and in survival it spawns slimes and night mobs (not on Minestom, which spawns none) that can kill bots mid-route. If the game does not use them, server_command "difficulty peaceful" before player_test; if it does, test with them on purpose.

KEEP IT PLAYED THROUGH
- Save a passing playthrough with player_test save=<name>. An attack without a target in reach counts as a miss. Replay reports how many swings missed. Use the same project= as dev_cycle, which replays it after deploy and restart. A saved route's until lines get a max from the ticks they waited: a replay stops at a cue that does not come within that max; raise it in the saved file if the wait may be longer.
- A dev_cycle that deploys a new jar is a code change (an unchanged jar or a failed build is not; dev_cycle restart=true also restarts an unchanged jar): it reopens every reached objective, and msc_status and dev_cycle list the open ones until a bot reaches them again. Replay after the last change, not before it.
- "no walkable path from spawn": a gap wider than a sprint jump, a drop that hurts, a wall or a door the route cannot open. Fix the level (or give the player the way you meant: a ladder, a bridge, a button that opens the door), then play again. "a bot walked it (date); the static check finds no path now": a bot did reach it, but the world is not the one it walked: rebuild what changed or play it again.
- A jump the bot misses is hard for players too: widen it or say how in the game.

RESET BEFORE EACH PLAYTHROUGH
- Scores and objectives that accumulate (wins, coins, kills, round reached) keep their value between runs, and an objective already met before a run is reported as not done by it. Before each player_test, put them back: server_command "scoreboard players reset MscTester <objective>" (or set 0) for every bot that played (MscTester unless name= or "Ann: ..." lines named others; Minestom has no vanilla commands, so reset through a command your game registers), clear each bot's items, put blocks the game changes (doors, levers, broken walls) back.
- player_test fresh=true does the bots' part in the same call: it resets every bot of the call (scores, items, effects, xp, health, food), puts it at the spawn: line and rejoins it, so your join handler gives the kit again. Blocks and your game's own state stay yours to reset. On Minestom it rejoins each bot, a new player (no items, effects or lost health), and moves it to the spawn: line.
- Arena rebuilt: save it once with structure_save, and at each reset Structures.place it back (Paper, Fabric, NeoForge, Forge, Minestom). Players back and their items: Players.snapshot at round start, Players.restore at reset.
- Better: give the game its own round reset (scores to zero, arena rebuilt, players back at spawn) and play through it, so a bot run tests the reset players will meet too. Saved progress that must survive a restart is not round state: reset only what a new round starts fresh.
- Players.heal clears fall distance on Paper. Minestom, Fabric, NeoForge and Forge retain it. Move players to a safe landing spot before treating the round reset as safe.
- Test each part of the craft with a run: a loss and the retry after it, a full round to its end and time it, and a second round after the reset.

CHECK
- msc_status shows no "game objectives not played through" lines, and each objective's check is one you would accept as proof from a tester.

SOURCE REVIEW (dev_cycle lists findings after the open reviews; each names its fix)
- State only in memory: scores, coins, homes, progress keyed by player are lost at every restart when they must survive one (per-round maps need no saving). Save them (a file, the platform's data store) and load them at startup; save again in onDisable (Paper), SERVER_STOPPING (Fabric), ServerStoppingEvent (NeoForge, Forge) or a Minestom shutdown task. Cooldowns and caches may stay in memory.
- Blocking on the tick thread: Thread.sleep, HTTP, database or file reads in an event handler or a tick task freeze the server. Run them async (Paper runTaskAsynchronously, Folia getAsyncScheduler, CompletableFuture elsewhere) and apply the result on the server thread: world, entity and inventory changes inside the async part are flagged (async-world).
- Leaks: register listeners once at startup, never in a join handler. Start one repeating task for all players or cancel the handle on quit; shut down every Timer or executor you create when the plugin or mod stops (Paper cancels its own scheduler tasks on disable).
- Commands that change the world (blocks, time, weather, explosions, game mode, console commands) need a permission check: hasPermission and plugin.yml on Paper, .requires on Brigadier, a condition on Minestom.
- The checks are patterns: a finding you have reason to keep is fine: put `// msc-review-ok: <check>` (the name in brackets in the finding) in that file, with the reason, and it drops off the list; fix the rest and dev_cycle again.
