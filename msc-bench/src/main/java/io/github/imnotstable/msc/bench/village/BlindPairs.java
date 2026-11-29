package io.github.imnotstable.msc.bench.village;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.imnotstable.msc.bench.StrictJson;
import io.github.imnotstable.msc.process.AtomicFile;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Offline ballots. Only the four anonymous images and the question go to a judge, in a temporary folder outside the
 * field output (which holds labels and builders). A vote counts only for the exact images and question it judged.
 * The village and game fields (ADR 0134, ADR 0148) differ only in the question and the second image.
 */
final class BlindPairs {
    private static final Gson JSON = new Gson();
    static final String VILLAGE_QUESTION = """
            Two villages were built for the same brief on the same land. Inspect both overhead renders
            (A1.png and B1.png) and both eye-level tour sheets (A2.png and B2.png).
            Which village would make an arriving player want to stay? Consider building variety, fit to the land,
            detail and atmosphere. Give one line on each village, then write A or B alone on the last line.
            """;
    static final String QUESTION_HASH = hash(VILLAGE_QUESTION);
    record Ballot(int a, int b, String judge, String id) {}
    /** A saved vote's identity: the ordered pair, its judge, both image fingerprints and the question it answered. */
    private record Key(String a, String b, String judge, String imagesA, String imagesB, String question) {}
    private record Pair(int a, int b) {
        static Pair of(int i, int j) {
            return new Pair(Math.min(i, j), Math.max(i, j));
        }
    }

    private final VillageField field;
    private final String question;
    private final String questionHash;
    /** The second image of each review beside render.png: tour.png for villages, eye.png for games. */
    private final String second;
    final List<Ballot> ballots = new ArrayList<>();
    /** Per run: SHA-256 of its render.png then second image's bytes. */
    final List<String> fingerprints = new ArrayList<>();

    BlindPairs(VillageField field) throws IOException {
        this(field, VILLAGE_QUESTION, "tour.png");
    }

    BlindPairs(VillageField field, String question, String second) throws IOException {
        this.field = field;
        this.question = question;
        this.second = second;
        questionHash = hash(question);
        int size = field.runs().size();
        List<Integer> ring = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            ring.add(i);
            VillageField.Run run = field.runs().get(i);
            labels.add(run.label());
            Path dir = review(i);
            MessageDigest hash = sha256();
            for (String name : List.of("render.png", second)) {
                try (InputStream stream = Files.newInputStream(dir.resolve(name))) {
                    hash.update(stream.readAllBytes());
                }
            }
            fingerprints.add(HexFormat.of().formatHex(hash.digest()));
        }
        VillageRing.shuffle(ring);
        Set<Pair> pairs = new LinkedHashSet<>();
        for (int i = 0; i < size; i++) {
            for (int step = 1; step <= Math.min(2, size - 1); step++) {
                pairs.add(Pair.of(ring.get(i), ring.get((i + step) % size)));
            }
        }
        for (String extra : field.extraPairs()) {
            String[] sides = extra.split(":", -1);
            int a = sides.length == 2 ? labels.indexOf(sides[0]) : -1;
            int b = sides.length == 2 ? labels.indexOf(sides[1]) : -1;
            if (a < 0 || b < 0 || a == b) {
                throw new IllegalArgumentException("extraPairs needs two distinct field labels per pair: " + extra);
            }
            pairs.add(Pair.of(a, b));
        }
        for (Pair pair : pairs) {
            for (int a : List.of(pair.a(), pair.b())) {
                int b = a == pair.a() ? pair.b() : pair.a();
                VillageField.Run left = field.runs().get(a);
                VillageField.Run right = field.runs().get(b);
                String judge = field.judges().stream().filter(j -> !VillageField.sameModel(j, left.builder())
                        && !VillageField.sameModel(j, right.builder()))
                        .findFirst().orElseThrow(() -> new IllegalArgumentException("no independent judge for "
                                + left.label() + " and " + right.label()));
                byte[] key = JSON.toJson(List.of(left.label(), right.label(), left.builder(), right.builder(), judge,
                        fingerprints.get(a), fingerprints.get(b), questionHash)).getBytes(StandardCharsets.UTF_8);
                ballots.add(new Ballot(a, b, judge, HexFormat.of().formatHex(sha256().digest(key))));
            }
        }
    }

    private static String hash(String text) {
        return HexFormat.of().formatHex(sha256().digest(text.getBytes(StandardCharsets.UTF_8)));
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        }
    }

    private Path review(int index) {
        return field.output().resolve("reviews").resolve(field.runs().get(index).label());
    }

    /** Writes fresh packets to a new temporary folder and returns it; assignments.jsonl names each packet's path. */
    Path prepare() throws IOException {
        Path packets = Files.createTempDirectory("msc-packets-");
        StringBuilder assignments = new StringBuilder();
        for (Ballot ballot : ballots) {
            Path packet = Files.createDirectory(packets.resolve(ballot.id()));
            copyImages(ballot.a(), "A", packet);
            copyImages(ballot.b(), "B", packet);
            Files.writeString(packet.resolve("question.txt"), question);
            assignments.append(JSON.toJson(Map.of("packet", ballot.id(), "path", packet.toString(),
                    "judge", ballot.judge()))).append('\n');
        }
        Files.createDirectories(votes());
        AtomicFile.replace(field.output().resolve("assignments.jsonl"), f -> Files.writeString(f, assignments));
        return packets;
    }

    /** Returned ballots: votes/&lt;packet id&gt;.json, written by the operator, never inside a judge's packet. */
    Path votes() {
        return field.output().resolve("votes");
    }

    private void copyImages(int index, String side, Path folder) throws IOException {
        Files.copy(review(index).resolve("render.png"), folder.resolve(side + "1.png"));
        Files.copy(review(index).resolve(second), folder.resolve(side + "2.png"));
    }

    int[][] wins() throws IOException {
        int[][] wins = new int[field.runs().size()][field.runs().size()];
        Map<Key, String> cache = savedVotes();
        for (Ballot ballot : ballots) {
            String a = field.runs().get(ballot.a()).label();
            String b = field.runs().get(ballot.b()).label();
            String answer = cache.get(new Key(a, b, ballot.judge(), fingerprints.get(ballot.a()),
                    fingerprints.get(ballot.b()), questionHash));
            Path vote = votes().resolve(ballot.id() + ".json");
            if (Files.exists(vote)) {
                JsonObject data = voteObject(Files.readString(vote), vote);
                if (!ballot.judge().equals(string(data, "judge"))) {
                    throw new IOException("vote must come from the assigned independent judge in " + vote);
                }
                String packetAnswer = choice(string(data, "answer"), vote);
                if (answer != null && !answer.equals(packetAnswer)) {
                    throw new IOException("conflicting saved and packet votes for " + ballot.id());
                }
                answer = packetAnswer;
            }
            if (answer == null) {
                throw new IOException("missing vote from " + ballot.judge() + " for packet " + ballot.id());
            }
            if (answer.equals("A")) {
                wins[ballot.a()][ballot.b()]++;
            } else {
                wins[ballot.b()][ballot.a()]++;
            }
        }
        return wins;
    }

    private Map<Key, String> savedVotes() throws IOException {
        Map<Key, String> votes = new HashMap<>();
        if (field.judgements() == null) {
            return votes;
        }
        Set<Key> requested = new HashSet<>();
        for (Ballot ballot : ballots) {
            requested.add(new Key(field.runs().get(ballot.a()).label(), field.runs().get(ballot.b()).label(), ballot.judge(),
                    fingerprints.get(ballot.a()), fingerprints.get(ballot.b()), questionHash));
        }
        try (BufferedReader reader = Files.newBufferedReader(field.judgements())) {
            for (String line; (line = reader.readLine()) != null;) {
                if (line.isBlank()) {
                    continue;
                }
                JsonObject data = voteObject(line, field.judgements());
                Key key = new Key(string(data, "a"), string(data, "b"), string(data, "judge"), optional(data, "imagesA"),
                        optional(data, "imagesB"), optional(data, "question"));
                if (!requested.contains(key)) {
                    continue;
                }
                String answer = string(data, "answer");
                if (!answer.isBlank()) {
                    String last = lastLine(answer);
                    if (last.equalsIgnoreCase("A") || last.equalsIgnoreCase("B")) {
                        String value = choice(answer, field.judgements());
                        String old = votes.putIfAbsent(key, value);
                        if (old != null && !old.equals(value)) {
                            throw new IOException("conflicting saved votes for " + key);
                        }
                    }
                }
            }
        }
        return votes;
    }

    private static JsonObject voteObject(String line, Path source) throws IOException {
        JsonElement tree = StrictJson.parse(line, source.toString());
        if (!tree.isJsonObject()) {
            throw new IOException("expected a vote object in " + source);
        }
        return tree.getAsJsonObject();
    }

    private static String string(JsonObject row, String name) throws IOException {
        JsonElement value = row.get(name);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
            throw new IOException("vote is missing text field " + name);
        }
        return value.getAsString();
    }

    /** A text field that may be absent; absent never matches a hash, so such a vote is ignored. */
    private static String optional(JsonObject row, String name) throws IOException {
        return row.has(name) ? string(row, name) : "";
    }

    private static String lastLine(String answer) {
        return answer.strip().lines().reduce((first, next) -> next).orElse("").strip().replaceAll("^[*]+|[*.]+$", "");
    }

    private static String choice(String answer, Path file) throws IOException {
        String last = lastLine(answer);
        if (!last.equalsIgnoreCase("A") && !last.equalsIgnoreCase("B")) {
            throw new IOException("last answer line must be A or B in " + file);
        }
        return last.equalsIgnoreCase("A") ? "A" : "B";
    }
}
