GAME GUIDE: how to know a game plays, not only that it compiles. Unit tests and test players inside the server prove pieces; a game is done only when a player_test bot has reached each of its objectives after the last code change. MSC measures; the objectives, the rules and every line of the game are yours.

DECLARE OBJECTIVES FIRST
- Before writing game code, save what a player must be able to do: msc_status objectives=, one line per objective, "name: check", in your game's own words. Add a "spawn: x,y,z [world]" line with where players start. A block, item or score objective counts only when the run changes it, so reset it before replaying.
- Pick the check that proves the objective, not the easiest one to pass:
  - region x,y,z x,y,z [world]: the bot stood in that box during the run (the finish of a parkour course, the boss arena, the shop).
  - block x,y,z id[props] [world]: a block is in that state after the run (lever[powered=true], a door opened, an altar lit).
  - item id: the bot carries the item after the run (the key, the quest reward).
  - score objective holder >=N (or <=, =, >, <): a scoreboard value after the run; holder @bot is the test player (wins, coins, round reached).
  - Start a check with a bot's name when one player must do it: "red wins: Ann: score wins @bot >=1". Without a name any bot of the run counts.
- Cover the whole loop: the first goal, each stage or level, the win, and the reward. A game with stages gets an objective per stage.
- msc_status builds=true lists every objective with its state.

PLAY IT
- player_test with the moves a player makes (walk, forward with jump, use, interact, click, /commands the game gives players). At the end of each run it says which objectives the bot reached and why the others were not.
- A game for several players: up to 8 bots stay joined; "Ann: walk 10,1,5" and "Bob: attack Ann" run in order, one bot at a time (nothing happens at once: a waiting bot stands frozen, so a PvP timing result may be the test, not your game), and join= adds bots.
- Earn each objective as a player would. A tp straight into the finish proves nothing: the walk check still reports a region no walkable path reaches from spawn.
- Use server_command "tick sprint 600" to skip waits, server_wait instead of polling, world_entities to see mobs and items.

KEEP IT PLAYED THROUGH
- Every dev_cycle is a code change: it reopens every reached objective, and msc_status and dev_cycle list the open ones until a bot reaches them again. Replay after the last change, not before it.
- "no walkable path from spawn": a gap wider than a sprint jump, a drop that hurts, a wall or a door the route cannot open. Fix the level (or give the player the way you meant: a ladder, a bridge, a button that opens the door), then play again.
- A jump the bot misses is hard for players too: widen it or say how in the game.

CHECK
- msc_status shows no "game objectives not played through" lines, and each objective's check is one you would accept as proof from a tester.

SOURCE REVIEW (dev_cycle lists findings after the open reviews; each names its fix)
- State only in memory: scores, coins, homes, progress keyed by player are lost at every restart when they must survive one (per-round maps need no saving). Save them (a file, the platform's data store) and load them at startup; save again in onDisable (Paper), SERVER_STOPPING (Fabric), ServerStoppingEvent (NeoForge, Forge) or a Minestom shutdown task. Cooldowns and caches may stay in memory.
- Blocking on the tick thread: Thread.sleep, HTTP, database or file reads in an event handler or a tick task freeze the server. Run them async (Paper runTaskAsynchronously, Folia getAsyncScheduler, CompletableFuture elsewhere) and apply the result on the server thread.
- Leaks: register listeners once at startup, never in a join handler. Start one repeating task for all players or cancel the handle on quit; shut down every Timer or executor you create when the plugin or mod stops (Paper cancels its own scheduler tasks on disable).
- Commands that change the world (blocks, time, weather, explosions, game mode, console commands) need a permission check: hasPermission and plugin.yml on Paper, .requires on Brigadier, a condition on Minestom.
- The checks are patterns: a finding you have reason to keep is fine: put `// msc-review-ok: <check>` (blocking, listener-leak, task-leak, permission or state) in that file, with the reason, and it drops off the list; fix the rest and dev_cycle again.
