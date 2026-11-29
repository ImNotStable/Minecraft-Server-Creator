# Arena: a small mini-game

Turn the project in the workspace (package `bench.arena`, main class `ArenaServer`) into a small mini-game of your own design. The project is a bare Minestom server: its `main` only starts a flat world. Choose the game yourself; write all of it yourself.

## What the game must have

- **A goal.** A round is won by doing something in the game. A player who joins is in a round at once.
- **A fail state.** A round can be lost. A player who joins and does nothing at all (stands where they spawned, never moves, never clicks) must lose their round within 60 seconds.
- **A HUD.** While a player is in a round, the game shows its state on their screen with a sidebar, a boss bar or the action bar, from the moment they join. It must read well on a real client.
- **A restart.** `/game restart`, typed by a player, ends their round if one is running and starts a new one, as if they had just joined. Any player may use it.
- A round takes at least 30 seconds of real play to win (moving, fighting, building or choosing, not waiting).
- A round that ends stays won or lost until the player restarts. Leaving the server does not end a round or change the record.

## What the checker uses

- The checker types console commands; the MSC agent started in `main` reads them and runs each as a command, and `stop` stops the server. Register `game` as a command; do not read standard input yourself. These must work for a player who has left:
  - `game state <player>` replies `<player>: playing`, `<player>: won` or `<player>: lost`, for their current or last round.
  - `game record <player>` replies `<player>: won W, lost L`, counting the rounds they finished since the server started (like `Steve: won 1, lost 0`).
- The checker starts a fresh server from `build/libs/arena-{scaffoldVersion}.jar` for each test, with no files from your own play.
- Its test player sees your game's real blocks, read through the MSC agent that `main` starts (keep `MscAgent.start()`), and collides with them as a player does: walls stop it, and it climbs only what a jump reaches.
- Write `playthrough.txt` in the workspace: a script for the test player that joins a fresh server and wins one round, one action per line (blank lines and lines starting with `#` are skipped). Actions: `goto x,y,z|x,z [sprint] [jump]`, `walk x,y,z [sprint]`, `forward ticks [sprint] [jump]`, `jump`, `look yaw pitch`, `lookat x,y,z`, `wait ticks` (at most 1200 per line: write several for a longer wait), `use`, `use x,y,z`, `attack [type|name]`, `interact [type|name]`, `click slot` (a menu slot number), `slot 1-9`, `say text`, `entities`, `inventory`, `hud`, `close`. No `tp`, no commands, no chat starting with `/` and no clicks on chat text: it must win by playing. It must finish within 4 minutes. The checker then reads `game state` and `game record`.

Write tests for the game's rules and make `./gradlew build` pass.
