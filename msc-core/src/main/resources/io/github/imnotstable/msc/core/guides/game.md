GAME GUIDE: how to know a game plays, not only that it compiles. Unit tests and test players inside the server prove pieces; a game is done only when a player_test bot has reached each of its objectives after the last code change. MSC measures; the objectives, the rules and every line of the game are yours.

DECLARE OBJECTIVES FIRST
- Before writing game code, save what a player must be able to do: msc_status objectives=, one line per objective, "name: check", in your game's own words. Add a "spawn: x,y,z [world]" line with where players start. A block, item or score objective counts only when the run changes it, so reset it before replaying.
- Pick the check that proves the objective, not the easiest one to pass:
  - region x,y,z x,y,z [world]: the bot stood in that box during the run (the finish of a parkour course, the boss arena, the shop).
  - block x,y,z id[props] [world]: a block is in that state after the run (lever[powered=true], a door opened, an altar lit).
  - item id: the bot carries the item after the run (the key, the quest reward).
  - score objective holder >=N (or <=, =, >, <): a scoreboard value after the run; holder @bot is the test player (wins, coins, round reached).
- Cover the whole loop: the first goal, each stage or level, the win, and the reward. A game with stages gets an objective per stage.
- msc_status builds=true lists every objective with its state.

PLAY IT
- player_test with the moves a player makes (walk, forward with jump, use, interact, click, /commands the game gives players). At the end of each run it says which objectives the bot reached and why the others were not.
- Earn each objective as a player would. A tp straight into the finish proves nothing: the walk check still reports a region no walkable path reaches from spawn.
- Use server_command "tick sprint 600" to skip waits, server_wait instead of polling, world_entities to see mobs and items.

KEEP IT PLAYED THROUGH
- Every dev_cycle is a code change: it reopens every reached objective, and msc_status and dev_cycle list the open ones until a bot reaches them again. Replay after the last change, not before it.
- "no walkable path from spawn": a gap wider than a sprint jump, a drop that hurts, a wall or a door the route cannot open. Fix the level (or give the player the way you meant: a ladder, a bridge, a button that opens the door), then play again.
- A jump the bot misses is hard for players too: widen it or say how in the game.

CHECK
- msc_status shows no "game objectives not played through" lines, and each objective's check is one you would accept as proof from a tester.
