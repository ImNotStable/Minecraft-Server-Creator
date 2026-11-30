package io.github.imnotstable.msc.bot;

import io.github.imnotstable.msc.bot.Bot.StepResult;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The test player's actions, one per script line. Each runs on the tick thread until it reports a result. */
final class Script {
    static final String HELP = "goto x,y,z|x,z [sprint] [jump], walk x,y,z [sprint], forward ticks [sprint] [jump], jump, look yaw pitch, "
            + "lookat x,y,z, wait ticks, until chat|title|actionbar|sidebar|bossbar text|health<=N|near x,y,z [r]|dead "
            + "[max ticks], use, use x,y,z, attack [type|name] (bare: the nearest entity in reach, not your fellow test players; attack player for PvP), interact [type|name], click slot|text, "
            + "slot 1-9, say text, /command, tp x,y,z, entities, inventory, hud, view, close";
    /** How far from the eyes to an entity's middle attack and interact look, as before: hitbox reach is about 3. */
    private static final double REACH = 4.5;

    /**
     * The result of {@code use x,y,z}. The packet is sent from any distance and many servers (Minestom) accept it, so
     * say when a real player could not have reached the block: a test that passes only from there proves nothing.
     */
    static String clicked(double eyeDistance) {
        return eyeDistance <= REACH + 0.5 ? "clicked the block"
                : String.format(Locale.ROOT, "clicked the block from %.1f blocks: beyond a player's reach (%.1f), goto closer", eyeDistance, REACH);
    }
    static final int MAX_TICKS = 20 * 60;

    private Script() {
    }

    private static StepResult success(String text) {
        return new StepResult(text, true, null);
    }

    private static StepResult failure(String text) {
        return new StepResult(text, false, null);
    }

    abstract static class Step {
        private final String text;
        private final CompletableFuture<StepResult> result = new CompletableFuture<>();
        protected long startTick;

        Step(String text) {
            this.text = text;
        }

        String text() {
            return text;
        }

        /** A movement step: a server teleport ends it, since where it was going no longer applies. */
        boolean endsOnTeleport() {
            return false;
        }

        /** Called once before {@link #start}, without the player's lock, for work that may wait. */
        void prepare(TestPlayer p) {
        }

        /** Called once, under the player's lock, before the step's first tick. */
        void start(TestPlayer p) {
            startTick = p.ticks();
        }

        Physics.Input input(TestPlayer p) {
            return Physics.Input.NONE;
        }

        /** After each tick: true when the step is over (and has finished). */
        boolean check(TestPlayer p) {
            return result.isDone();
        }

        long elapsed(TestPlayer p) {
            return p.ticks() - startTick;
        }

        void finish(String text) {
            finish(success(text));
        }

        void fail(String text) {
            finish(failure(text));
        }

        void finish(StepResult outcome) {
            result.complete(outcome);
        }

        /** The result once the step has finished, else null. */
        String resultNow() {
            StepResult outcome = result.getNow(null);
            return outcome == null ? null : outcome.text();
        }

        /** How long a step may take: its own limit and some slack for a slow server. */
        static final java.time.Duration WAIT = java.time.Duration.ofSeconds(MAX_TICKS / 20 + 10);

        StepResult await(java.time.Duration wait) throws InterruptedException {
            try {
                return result.get(wait.toMillis(), TimeUnit.MILLISECONDS);
            } catch (ExecutionException e) {
                return failure("error: " + e.getCause());
            } catch (TimeoutException e) {
                return failure("stopped: no result (the server may have stopped)");
            }
        }
    }

    static String operation(String line) {
        return line.split("[\\s,]+", 2)[0].toLowerCase(Locale.ROOT);
    }

    static Step parse(String raw) {
        String line = raw.strip();
        if (line.startsWith("/")) {
            String command = ChatLine.command(line);
            return once(line, p -> {
                p.chat(command);
                return "sent";
            }, 10);
        }
        if (line.matches("(?i)until(\\s.*)?")) {
            return Until.of(line);
        }
        // Coordinates may be written "x,y,z", "x, y, z" or "x y z": join the numbers into one comma list.
        String[] tokens = line.split("[\\s,]+");
        List<String> words = new java.util.ArrayList<>();
        words.add(tokens[0]);
        StringBuilder nums = new StringBuilder();
        int i = 1;
        while (i < tokens.length && tokens[i].matches("[-+]?\\d*\\.?\\d+")) {
            nums.append(nums.isEmpty() ? "" : ",").append(tokens[i++]);
        }
        if (!nums.isEmpty()) {
            words.add(nums.toString());
        }
        while (i < tokens.length) {
            words.add(tokens[i++]);
        }
        String[] w = words.toArray(String[]::new);
        String op = operation(line);
        List<String> flags = List.of(w).subList(Math.min(2, w.length), w.length);
        boolean sprint = flags.contains("sprint");
        boolean jump = flags.contains("jump");
        return switch (op) {
            case "goto" -> {
                double[] v = numbers(arg(w, line), 2, 3, line);
                yield new Goto(line, v[0], v.length == 3 ? v[1] : Double.NaN, v[v.length - 1], sprint, jump);
            }
            case "walk" -> {
                double[] v = numbers(arg(w, line), 3, 3, line);
                yield new Route(line, (int) Math.floor(v[0]), (int) Math.floor(v[1]), (int) Math.floor(v[2]), sprint);
            }
            case "forward" -> new Forward(line, (int) numbers(arg(w, line), 1, 1, line)[0], sprint, jump);
            case "jump" -> new Jump(line);
            case "wait" -> new Wait(line, (int) numbers(arg(w, line), 1, 1, line)[0]);
            case "look" -> {
                double[] v = numbers(arg(w, line), 2, 2, line);
                float yaw = (float) v[0];
                float pitch = (float) v[1];
                yield once(line, p -> {
                    p.yaw = yaw;
                    p.pitch = pitch;
                    return "ok";
                }, 0);
            }
            case "lookat" -> {
                double[] v = numbers(arg(w, line), 3, 3, line);
                yield once(line, p -> {
                    double dx = v[0] - p.body.x;
                    double dy = v[1] - (p.body.y + 1.62);
                    double dz = v[2] - p.body.z;
                    p.yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                    p.pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
                    return String.format("yaw %.0f pitch %.0f", p.yaw, p.pitch);
                }, 0);
            }
            case "use" -> {
                if (w.length == 1) {
                    yield once(line, p -> {
                        p.useItem();
                        return "used held item";
                    }, 5);
                }
                double[] v = numbers(w[1], 3, 3, line);
                yield once(line, p -> {
                    int bx = (int) Math.floor(v[0]);
                    int by = (int) Math.floor(v[1]);
                    int bz = (int) Math.floor(v[2]);
                    p.useOn(bx, by, bz);
                    return clicked(Math.sqrt(Math.pow(bx + 0.5 - p.body.x, 2) + Math.pow(by + 0.5 - (p.body.y + 1.62), 2)
                            + Math.pow(bz + 0.5 - p.body.z, 2)));
                }, 5);
            }
            case "attack" -> {
                String type = entityType(w);
                yield onceResult(line, p -> {
                    String hit = p.attackNearest(type, REACH);
                    return hit == null ? StepResult.miss(outOfReach(type)) : success("hit " + hit);
                }, 5);
            }
            case "interact" -> {
                String type = entityType(w);
                yield onceResult(line, p -> {
                    String hit = p.interactNearest(type, REACH);
                    return hit == null ? failure(outOfReach(type)) : success("clicked " + hit);
                }, 5);
            }
            case "click" -> {
                String what = line.substring(op.length()).strip();
                if (what.isEmpty()) {
                    throw new IllegalArgumentException("missing value: " + line);
                }
                if (what.matches("\\d+")) {
                    int slot = Integer.parseInt(what);
                    yield onceResult(line, p -> p.clickSlot(slot) ? success("clicked menu slot " + slot)
                            : failure("no menu open"), 5);
                }
                yield onceResult(line, p -> {
                    String ran = p.clickChat(what);
                    return ran == null ? failure("no clickable chat text has \"" + what + "\"") : success("clicked " + ran);
                }, 10);
            }
            case "inventory" -> afterKit(line, p -> "\n" + indent(p.inventoryReport()));
            case "hud" -> afterKit(line, p -> "\n" + indent(p.hudReport()));
            case "view" -> onceResult(line, p -> new StepResult("captured", true, p.screen()), 0);
            case "close" -> onceResult(line, p -> p.closeMenu() ? success("closed the menu") : failure("no menu open"), 2);
            case "slot" -> {
                int slot = (int) numbers(arg(w, line), 1, 1, line)[0];
                if (slot < 1 || slot > 9) {
                    throw new IllegalArgumentException("slot is 1 to 9: " + line);
                }
                yield once(line, p -> {
                    p.selectSlot(slot - 1);
                    return "ok";
                }, 1);
            }
            case "say" -> {
                List<String> parts = ChatLine.say(line.substring(3));
                yield once(line, p -> {
                    parts.forEach(p::chat);
                    return parts.size() == 1 ? "sent"
                            : "sent as " + parts.size() + " messages, split at spaces (a chat message is at most "
                                    + ChatLine.MAX + " characters)";
                }, 10);
            }
            case "tp" -> {
                double[] v = numbers(arg(w, line), 3, 3, line);
                yield new Teleport(line, v[0], v[1], v[2]);
            }
            case "entities" -> once(line, p -> {
                List<String> near = p.nearby(8);
                return near.isEmpty() ? "none tracked" : String.join("; ", near);
            }, 0);
            default -> throw new IllegalArgumentException("unknown action \"" + w[0] + "\". Actions: " + HELP);
        };
    }

    /** The optional entity type or name after attack or interact, as the entities action shows them. */
    private static String entityType(String[] w) {
        return w.length > 1 ? String.join(" ", List.of(w).subList(1, w.length)) : null;
    }

    private static String indent(String report) {
        return "  " + report.replace("\n", "\n  ");
    }

    private static String arg(String[] w, String line) {
        if (w.length < 2) {
            throw new IllegalArgumentException("missing value: " + line);
        }
        return w[1];
    }

    static double[] numbers(String text, int min, int max, String line) {
        String[] parts = text.split(",");
        if (parts.length < min || parts.length > max) {
            throw new IllegalArgumentException("expected " + (min == max ? min : min + " or " + max)
                    + " numbers in \"" + text + "\": " + line);
        }
        double[] out = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                out[i] = Double.parseDouble(parts[i].strip());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("not a number: \"" + parts[i] + "\" in " + line);
            }
        }
        return out;
    }

    private static String outOfReach(String type) {
        return "no " + (type == null ? "entity" : type) + " within reach";
    }

    @FunctionalInterface
    interface Act {
        String run(TestPlayer p);
    }

    /** A report that, right after a join, first waits for the join kit: the inventory comes a tick or so later. */
    private static Step afterKit(String text, Act act) {
        return new Step(text) {
            @Override
            void start(TestPlayer p) {
                super.start(p);
                check(p);
            }

            @Override
            boolean check(TestPlayer p) {
                if (!p.awaitingKit() && resultNow() == null) {
                    finish(act.run(p));
                }
                return super.check(p);
            }
        };
    }

    /** An action done at once, then a few ticks of waiting so its effects show up in the report. */
    private static Step once(String text, Act act, int settleTicks) {
        return onceResult(text, p -> success(act.run(p)), settleTicks);
    }

    private static Step onceResult(String text, java.util.function.Function<TestPlayer, StepResult> act, int settleTicks) {
        return new Step(text) {
            private StepResult done;

            @Override
            void start(TestPlayer p) {
                super.start(p);
                done = act.apply(p);
                if (settleTicks == 0) {
                    finish(done);
                }
            }

            @Override
            boolean check(TestPlayer p) {
                if (elapsed(p) >= settleTicks) {
                    finish(done);
                }
                return super.check(p);
            }
        };
    }

    static final class Wait extends Step {
        private final int asked;
        private final int ticks;

        Wait(String text, int ticks) {
            super(text);
            this.asked = ticks;
            this.ticks = Math.min(ticks, MAX_TICKS);
        }

        @Override
        boolean check(TestPlayer p) {
            if (elapsed(p) >= ticks) {
                finish(String.format(Locale.ROOT, "waited %.1fs", ticks / 20.0) + (asked > ticks ? ", cut from " + asked
                        + " ticks: wait is at most " + MAX_TICKS + "; for a timer use until" : ""));
            }
            return super.check(p);
        }
    }

    /**
     * Wait until something shows or happens, at most {@code max} ticks: ends on the first tick it holds. Chat and
     * titles count from the step before this one began, so a command's answer is not missed; the action bar, sidebar
     * and boss bars as they are on screen. A miss reports what the screen showed instead, so it reads as a finding.
     */
    static final class Until extends Step {
        private static final Pattern MAX = Pattern.compile("(?i)(.*?)\\s*\\bmax\\s+(\\d+)(?:\\s+saved)?");
        private static final Pattern HEALTH = Pattern.compile("(?i)health\\s*<=\\s*(\\d+(?:\\.\\d+)?)");
        private static final List<String> TEXTS = List.of("chat", "title", "actionbar", "sidebar", "bossbar");
        static final String FORMS = "until chat|title|actionbar|sidebar|bossbar <text>, until health<=N, "
                + "until near x,y,z [r], until dead; a last max <ticks> is the limit, not text";

        private final String kind;
        private final String text;
        private final double[] near;
        private final long max;
        /** The max was written by a playtest save, not by hand: a timeout says so. */
        private boolean saved;
        static final String SAVED_NOTE = " (max from the saved run; raise it in the route file if the game is just slower)";
        private long deathsAtStart;
        /** Index of the cue this until matched, or -1; the next until counts cues after it. */
        long matchedCue = -1;

        private Until(String line, String kind, String text, double[] near, long max) {
            super(line);
            this.kind = kind;
            this.text = text;
            this.near = near;
            this.max = max;
        }

        static Until of(String line) {
            Until until = build(line);
            until.saved = MAX.matcher(line.strip().substring(5).strip()).matches()
                    && line.strip().toLowerCase(Locale.ROOT).endsWith(" saved");
            return until;
        }

        private static Until build(String line) {
            String rest = line.strip().substring(5).strip();
            long max = MAX_TICKS;
            Matcher m = MAX.matcher(rest);
            if (m.matches()) {
                rest = m.group(1);
                max = m.group(2).length() > 9 ? Long.MAX_VALUE : Long.parseLong(m.group(2));
                if (max < 1 || max > MAX_TICKS) {
                    throw new IllegalArgumentException("until waits at most " + MAX_TICKS + " ticks (60 s), not "
                            + m.group(2) + ": " + line + ". Chain several until lines for a longer timer");
                }
            }
            String kind = rest.split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
            String arg = rest.substring(Math.min(rest.length(), kind.length())).strip();
            Matcher health = HEALTH.matcher(rest);
            if (health.matches()) {
                return new Until(line, "health", health.group(1), null, max);
            }
            if (kind.equals("dead") && arg.isEmpty()) {
                return new Until(line, kind, null, null, max);
            }
            if (kind.equals("near")) {
                double[] v = numbers(String.join(",", arg.split("[\\s,]+")), 3, 4, line);
                return new Until(line, kind, null, v.length == 4 ? v : new double[] {v[0], v[1], v[2], 2}, max);
            }
            if (TEXTS.contains(kind)) {
                if (arg.isEmpty()) {
                    throw new IllegalArgumentException("missing text: " + line);
                }
                return new Until(line, kind, arg.toLowerCase(Locale.ROOT), null, max);
            }
            throw new IllegalArgumentException("not an until: " + line + ". Forms: " + FORMS);
        }

        @Override
        void start(TestPlayer p) {
            super.start(p);
            deathsAtStart = p.deaths();
            if (watchesCue()) {
                TestPlayer.Heard cue = p.heardSinceUntil(this::matchesCue);
                if (cue != null) {
                    matchedCue = cue.index();
                    finish("already shown at step " + cue.step() + " (tick " + cue.tick() + ")");
                }
            }
        }

        private boolean matchedBy(TestPlayer.Heard cue) {
            if (cue != null) {
                matchedCue = cue.index();
            }
            return cue != null;
        }

        private boolean watchesCue() {
            return kind.equals("chat") || kind.equals("title");
        }

        private boolean matchesCue(String line) {
            return line.startsWith(TestPlayer.TITLE) ? kind.equals("title") && has(line.substring(TestPlayer.TITLE.length()))
                    : kind.equals("chat") && has(line);
        }

        private boolean has(String seen) {
            return seen != null && seen.toLowerCase(Locale.ROOT).contains(text);
        }

        private boolean holds(TestPlayer p) {
            return switch (kind) {
                case "chat", "title" -> matchedBy(p.heardSinceUntil(this::matchesCue));
                case "actionbar" -> has(p.hud().actionBar());
                case "sidebar" -> p.hud().sidebar().stream().anyMatch(this::has);
                case "bossbar" -> p.hud().bossbars().stream().anyMatch(this::has);
                case "health" -> p.health() <= Double.parseDouble(text);
                case "dead" -> p.dead() || p.deaths() > deathsAtStart;
                default -> distance(p) <= near[3];
            };
        }

        private double distance(TestPlayer p) {
            return Math.sqrt(Math.pow(p.body.x - near[0], 2) + Math.pow(p.body.y - near[1], 2)
                    + Math.pow(p.body.z - near[2], 2));
        }

        @Override
        boolean check(TestPlayer p) {
            if (resultNow() == null) {
                if (holds(p)) {
                    finish(String.format(Locale.ROOT, "seen at tick %d (%.1fs)", elapsed(p), elapsed(p) / 20.0));
                } else if (elapsed(p) >= max) {
                    fail("not seen in " + max + " ticks; " + missed(p) + (saved ? SAVED_NOTE : ""));
                }
            }
            return super.check(p);
        }

        /** What the player had instead: its own state for health, dead and near, then the last title, sidebar and chat. */
        private String missed(TestPlayer p) {
            List<String> parts = new java.util.ArrayList<>();
            switch (kind) {
                case "health", "dead" -> parts.add(p.healthText());
                case "near" -> parts.add(String.format(Locale.ROOT, "at %.1f,%.1f,%.1f, %.1f blocks away", p.body.x,
                        p.body.y, p.body.z, distance(p)));
                case "actionbar" -> parts.add("actionbar " + quoted(p.hud().actionBar()));
                case "bossbar" -> parts.add("bossbar " + quoted(String.join(" | ", p.hud().bossbars())));
                default -> {
                    // the title, sidebar and chat below are the state
                }
            }
            String title = p.hud().title();
            if (title != null && !title.isEmpty()) {
                parts.add("last title " + quoted(title));
            }
            List<String> sidebar = p.hud().sidebar();
            if (!sidebar.isEmpty()) {
                parts.add("sidebar " + quoted(sidebar.getFirst())
                        + (sidebar.size() > 1 ? " line 1 " + quoted(sidebar.get(1)) : " no lines"));
            }
            String chat = p.lastChat();
            if (chat != null) {
                parts.add("last chat " + quoted(chat));
            }
            return String.join(", ", parts.isEmpty() ? List.of("no title, sidebar or chat seen") : parts);
        }

        private static String quoted(String s) {
            return s == null || s.isEmpty() ? "none" : "\"" + s + "\"";
        }
    }


    /** {@code /tp} the player, then wait for the server to move it: a server without the command answers nothing. */
    static final class Teleport extends Step {
        private static final int WAIT_TICKS = 20;
        private final double x;
        private final double y;
        private final double z;
        private long moves;

        Teleport(String text, double x, double y, double z) {
            super(text);
            this.x = x;
            this.y = y;
            this.z = z;
        }

        @Override
        void start(TestPlayer p) {
            super.start(p);
            moves = p.serverMoves();
            p.chat("/tp " + p.name() + " " + x + " " + y + " " + z);
        }

        @Override
        boolean check(TestPlayer p) {
            if (p.serverMoves() > moves) {
                finish(String.format("moved to %.2f,%.2f,%.2f", p.body.x, p.body.y, p.body.z));
            } else if (elapsed(p) >= WAIT_TICKS) {
                fail("no teleport happened: the server did not move the player (it may have no /tp command)");
            }
            return super.check(p);
        }
    }

    static final class Jump extends Step {
        @Override
        boolean endsOnTeleport() {
            return true;
        }

        private boolean pressed;
        private boolean left;
        private double startY;
        private double top;

        Jump(String text) {
            super(text);
        }

        @Override
        Physics.Input input(TestPlayer p) {
            // Wait for the ground first: right after joining or a teleport the player may still be settling.
            boolean press = !pressed && p.body.onGround;
            if (press) {
                pressed = true;
                startY = p.body.y;
                top = startY;
            }
            return new Physics.Input(0, 0, press, false, p.yaw);
        }

        @Override
        boolean check(TestPlayer p) {
            if (pressed) {
                top = Math.max(top, p.body.y);
                left |= !p.body.onGround;
                if (left && p.body.onGround) {
                    finish(String.format("rose %.2f, landed at y=%.2f", top - startY, p.body.y));
                }
            }
            if (elapsed(p) > 60) {
                fail(pressed ? String.format("rose %.2f, still in the air at y=%.2f", top - startY, p.body.y)
                        : "could not jump: not standing on anything");
            }
            return super.check(p);
        }
    }

    /**
     * Follow the route {@code world_summary path} finds, block by block: walk the straight runs, jump at the edge of
     * each gap and onto each block up, drop where it drops. Reports the first place where the player falls off the
     * route or stops making progress, with the route step it was trying to reach.
     */
    static final class Route extends Step {
        @Override
        boolean endsOnTeleport() {
            return true;
        }

        private final int tx;
        private final int ty;
        private final int tz;
        private final boolean sprint;
        private List<int[]> route;
        private String noRoute;
        private final List<String> notes = new java.util.ArrayList<>();
        private int next = 1;
        private double best;
        private long bestTick;
        private int jumps;

        Route(String text, int tx, int ty, int tz, boolean sprint) {
            super(text);
            this.tx = tx;
            this.ty = ty;
            this.tz = tz;
            this.sprint = sprint;
        }

        @Override
        void prepare(TestPlayer p) {
            try {
                route = p.plan(new io.github.imnotstable.msc.protocol.world.BlockPos(tx, ty, tz), notes);
            } catch (Exception e) {
                noRoute = e.getMessage() == null ? e.toString() : e.getMessage();
            }
        }

        /** The planner's notes (a moved target) follow the text, so a failure reason stays first. */
        private String withNotes(String text) {
            if (notes.isEmpty()) {
                return text;
            }
            // a note starts "to x,y,z: "; the step line already names the target
            return text + " (target moved: " + notes.stream().map(n -> n.replaceFirst("^to \\S+: ", ""))
                    .collect(java.util.stream.Collectors.joining("; ")) + ")";
        }

        @Override
        void finish(String text) {
            super.finish(withNotes(text));
        }

        @Override
        void fail(String text) {
            super.fail(withNotes(text));
        }

        @Override
        void start(TestPlayer p) {
            super.start(p);
            best = Double.MAX_VALUE;
            bestTick = p.ticks();
            if (noRoute != null) {
                fail("no route: " + noRoute);
            } else if (route.size() < 2) {
                finish("already there");
            }
        }

        private int[] at(int i) {
            return route.get(i);
        }

        private static char move(int[] step) {
            return (char) step[3];
        }

        private double horizontal(TestPlayer p, int[] step) {
            return Math.hypot(step[0] + 0.5 - p.body.x, step[2] + 0.5 - p.body.z);
        }

        /** The furthest step of the straight, level walk that starts at the next step: aim there, not block by block. */
        private int aim() {
            int a = next;
            while (a + 1 < route.size() && move(at(a + 1)) == 'w' && move(at(a)) == 'w' && at(a + 1)[1] == at(a)[1]
                    && at(a + 1)[0] - at(a)[0] == at(a)[0] - at(a - 1)[0]
                    && at(a + 1)[2] - at(a)[2] == at(a)[2] - at(a - 1)[2]) {
                a++;
            }
            return a;
        }

        @Override
        Physics.Input input(TestPlayer p) {
            if (route == null || next >= route.size()) {
                return Physics.Input.NONE;
            }
            int[] step = at(next);
            int[] target = at(aim());
            double d = horizontal(p, target);
            p.yaw = (float) Math.toDegrees(Math.atan2(-(target[0] + 0.5 - p.body.x), target[2] + 0.5 - p.body.z));
            char move = move(step);
            boolean jumpAhead = move == 'j' || next + 1 < route.size() && move(at(next + 1)) == 'j';
            boolean jump = false;
            if (p.body.onGround) {
                if (move == 'u') {
                    jump = horizontal(p, step) < 1.3 && p.body.y < step[1] - 0.4;
                } else if (move == 'j') {
                    // Take off at the edge: the floor ends a few ticks ahead.
                    double lead = 2.5;
                    jump = !p.body.supportedAt(p.body.x + p.body.vx * lead, p.body.z + p.body.vz * lead, p.view());
                } else if (move != 'd' && p.body.horizontalCollision) {
                    jump = true;
                }
                if (jump && move == 'j') {
                    jumps++;
                }
            } else if (move == 'c') {
                jump = step[1] > p.body.y - 0.1;
            }
            boolean last = aim() == route.size() - 1;
            double forward = last && d < 0.6 ? 0.3 : 1;
            return new Physics.Input(forward, 0, jump, (sprint || jumpAhead) && d > 1.0, p.yaw);
        }

        private boolean reached(TestPlayer p, int i) {
            int[] step = at(i);
            double near = i == route.size() - 1 ? 0.4 : 0.6;
            return horizontal(p, step) < near && Math.abs(p.body.y - step[1]) < 0.6
                    && (p.body.onGround || move(step) == 'c');
        }

        @Override
        boolean check(TestPlayer p) {
            if (route == null || next >= route.size()) {
                return super.check(p);
            }
            for (int i = aim(); i >= next; i--) {
                if (reached(p, i)) {
                    next = i + 1;
                    best = Double.MAX_VALUE;
                    bestTick = p.ticks();
                    break;
                }
            }
            if (next >= route.size()) {
                finish(String.format("reached in %.1fs, %d steps%s", elapsed(p) / 20.0, route.size() - 1,
                        jumps > 0 ? ", " + jumps + (jumps == 1 ? " jump" : " jumps") : ""));
                return super.check(p);
            }
            int[] step = at(next);
            double d = Math.hypot(horizontal(p, step), p.body.y - step[1]);
            // The time limit comes before progress: a long walk makes progress every tick.
            if (p.body.onGround && p.body.y < Math.min(step[1], at(next - 1)[1]) - 1.5) {
                fail(String.format("fell: landed at %.1f,%.1f,%.1f, off the route %s", p.body.x, p.body.y,
                        p.body.z, where(next)));
            } else if (elapsed(p) > MAX_TICKS) {
                fail("timed out after 60s " + where(next));
            } else if (d < best - 0.1) {
                best = d;
                bestTick = p.ticks();
            } else if (p.ticks() - bestTick > 40) {
                fail(String.format("stuck at %.1f,%.1f,%.1f for 2s %s", p.body.x, p.body.y, p.body.z, where(next)));
            }
            return super.check(p);
        }

        /** "before step 4/12 (jump to 6,1,0)": the step the player was trying to make. */
        private String where(int i) {
            int[] s = at(i);
            String what = switch (move(s)) {
                case 'j' -> "jump";
                case 'u' -> "step up";
                case 'd' -> "drop";
                case 'c' -> "climb";
                default -> "walk";
            };
            return "before step " + i + "/" + (route.size() - 1) + " (" + what + " to " + s[0] + "," + s[1] + "," + s[2]
                    + ")";
        }
    }

    static final class Forward extends Step {
        @Override
        boolean endsOnTeleport() {
            return true;
        }

        private final int ticks;
        private final boolean sprint;
        private final boolean jump;
        private double sx;
        private double sz;

        Forward(String text, int ticks, boolean sprint, boolean jump) {
            super(text);
            this.ticks = Math.min(ticks, MAX_TICKS);
            this.sprint = sprint;
            this.jump = jump;
        }

        @Override
        void start(TestPlayer p) {
            super.start(p);
            sx = p.body.x;
            sz = p.body.z;
        }

        @Override
        Physics.Input input(TestPlayer p) {
            return new Physics.Input(1, 0, jump, sprint, p.yaw);
        }

        @Override
        boolean check(TestPlayer p) {
            if (elapsed(p) >= ticks) {
                finish(String.format("moved %.2f blocks", Math.hypot(p.body.x - sx, p.body.z - sz)));
            }
            return super.check(p);
        }
    }

    /**
     * Walk (or sprint) to a point, turning toward it every tick. With {@code jump} it jumps at ledges and over
     * one-block steps, the way a player crosses parkour.
     */
    static final class Goto extends Step {
        @Override
        boolean endsOnTeleport() {
            return true;
        }

        private final double tx;
        private final double ty;
        private final double tz;
        private final boolean sprint;
        private final boolean jump;
        private double best = Double.MAX_VALUE;
        private long bestTick;
        private double lowest;
        private int jumps;

        Goto(String text, double tx, double ty, double tz, boolean sprint, boolean jump) {
            super(text);
            this.tx = tx;
            this.ty = ty;
            this.tz = tz;
            this.sprint = sprint;
            this.jump = jump;
        }

        @Override
        void start(TestPlayer p) {
            super.start(p);
            lowest = p.body.y;
            bestTick = p.ticks();
        }

        private double distance(TestPlayer p) {
            return Math.hypot(tx - p.body.x, tz - p.body.z);
        }

        @Override
        Physics.Input input(TestPlayer p) {
            double d = distance(p);
            p.yaw = (float) Math.toDegrees(Math.atan2(-(tx - p.body.x), tz - p.body.z));
            if (d < 0.25) {
                return new Physics.Input(0, 0, false, false, p.yaw);
            }
            boolean jumpNow = false;
            if (jump && p.body.onGround) {
                double lead = sprint ? 3.0 : 2.5;
                boolean ledge = !p.body.supportedAt(p.body.x + p.body.vx * lead, p.body.z + p.body.vz * lead, p.view());
                jumpNow = p.body.horizontalCollision || ledge && d > 0.8;
                if (jumpNow) {
                    jumps++;
                }
            }
            // Ease off near the target so friction stops the player on it.
            double forward = d < 0.6 ? 0.3 : 1;
            return new Physics.Input(forward, 0, jumpNow, sprint && d > 1.5, p.yaw);
        }

        @Override
        boolean check(TestPlayer p) {
            double d = distance(p);
            lowest = Math.min(lowest, p.body.y);
            boolean levelOk = Double.isNaN(ty) || Math.abs(p.body.y - ty) < 1.01;
            if (d < 0.35 && p.body.onGround && levelOk) {
                finish(String.format("reached in %.1fs%s", elapsed(p) / 20.0, jumps > 0 ? ", " + jumps + " jumps" : ""));
            } else if (!Double.isNaN(ty) && p.body.onGround && p.body.y < ty - 2.5) {
                fail(String.format("fell: landed at y=%.2f, %.1f blocks from the target", p.body.y, d));
            } else if (elapsed(p) > MAX_TICKS) {
                // Before progress: a long walk makes progress every tick.
                fail(String.format("timed out after 60s, %.1f blocks from the target", d));
            } else if (d < best - 0.1) {
                best = d;
                bestTick = p.ticks();
            } else if (p.ticks() - bestTick > 40) {
                fail(String.format("blocked: no progress for 2s, %.1f blocks from the target", d));
            }
            return super.check(p);
        }
    }
}
