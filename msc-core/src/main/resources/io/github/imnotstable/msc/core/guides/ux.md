UX GUIDE: how a server feels polished. The standard library the template ships (Gui, ItemBuilder, Sidebar (Boards on Minestom), ParticleEffect, Text, PlayerData) does the plumbing; every look, sound and line of text is yours, designed for this server. It has no stock themes, sounds or messages.

EVERY ACTION GETS FEEDBACK
- Sound + text + (often) particles. Choose one sound per meaning for this server (click, success, failure, reward) and keep to it; a failure says why and what to do.
- Pick the right channel: chat for things to keep, action bar for live values (mana, cooldowns, combo), title/subtitle for big moments (region entered, boss down, level up), boss bar for progress over time (event timer, objective, boss health), sidebar for the few numbers a player checks often.
- Tab list header and footer (`Feedback.tabList`) for who and where (server, mode, players online), updated on change.
- Never spam: one message per action, cooldowns on repeated warnings.

TEXT
- MiniMessage with a style you design for this server: its own prefix, one colour per meaning, used the same everywhere. Gradients only for names and headings.
- Numbers formatted (Format: thousands, durations), symbols that fit the server's theme for quick reading.

SIDEBAR
- On Minestom the per-player sidebar is Boards, not Sidebar. A few lines with a title, grouped: who you are, what you have, where you are, what to do next, in this game's terms. Update on change, not every tick.

TEAMS
- Team colour on the nametag: Nametags.set(player, prefix, suffix, color) on Paper and Minestom (clear with Nametags.clear); team membership and scoring come from the core Game.teams() API.

MENUS (Gui)
- A menu is a screen you design: your own Gui.Theme on Paper (border, filler, click sound; elsewhere there is no Theme: set the border and filler items and play the click sound in the handler), a deliberate layout, an icon per entry (your own textures and models), a name and a few lore lines (what it is, what it costs, what a click does).
- State shows on the icon: locked entries greyed with the requirement, owned ones glowing (ItemBuilder.glow()), the selected one marked.
- Back and close buttons in the same slots on every page; paged menus (Gui.Nav with your buttons) for long lists; a confirm screen you lay out for spending.
- Click sounds, and the menu refreshes in place instead of closing.

WORLD AND MOMENTS
- Holograms (TextDisplay) over NPCs, shops and objectives; particles to mark interactables and paths (ParticleEffect along shapes).
- Big moments get a sequence: title, sound, particles, a short delay, then the reward message.
- A player leaves a game as they came: snapshot on join, restore on leave and on quit.
- First join: a welcome title, a short guided first objective, and a starter kit, not a wall of chat.

CHECK
- player_test: join as a bot, click through every menu and command, read what the player sees. Nothing a player can do should end in silence or a stack trace.
- player_test hud ends with "HUD FINDING" lines, each with its fix: sidebar over 15 lines or 40 characters wide, raw JSON in text, an action bar swapped for an unrelated text within 1 s, a title that stays over 10 s, an empty boss bar title, a failed pack. List only; fix what is real for your design.
- player_test view shows the screen a player sees: the eye view with the HUD where a client at GUI scale 2 puts it (sidebar, boss bars, title, action bar, hotbar). Check the HUD against the scene: a title over the arena, a sidebar hiding the goal, bars pushed into play, text lost on a bright floor. Shapes and font are approximate; positions are not.
