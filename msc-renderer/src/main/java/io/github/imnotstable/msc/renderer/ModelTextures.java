package io.github.imnotstable.msc.renderer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Finds the textures a block's own blockstate and model choose, as the client does: the blockstate's matching variant
 * (or first multipart part), then the model's parent chain and its {@code #name} references. Anything missing or
 * malformed gives no answer for that face kind, so the caller falls back to guessing by name.
 */
final class ModelTextures {
    static final int MAX_PARENTS = 8;
    /**
     * Per face kind (top, side, bottom): texture keys tried before the model's first element face, that face, and keys
     * tried after it. A side key comes before the north face, which is the front of a block that turns to face you.
     */
    private static final List<List<String>> KEYS_FIRST = List.of(List.of(), List.of("side", "all"), List.of());
    private static final String[] ELEMENT_FACE = {"up", "north", "down"};
    private static final List<List<String>> KEYS = List.of(List.of("up", "top", "end", "all"),
            List.of("north"), List.of("down", "bottom", "end", "all"));

    /** A texture: namespace and path below {@code textures/}, for example {@code minecraft}, {@code block/magma}. */
    record Ref(String namespace, String path) {
        static Ref parse(String id) {
            int colon = id.indexOf(':');
            return colon < 0 ? new Ref("minecraft", id) : new Ref(id.substring(0, colon), id.substring(colon + 1));
        }
    }

    private final TextureSource source;
    private final Map<String, Ref[]> cache = new ConcurrentHashMap<>();

    ModelTextures(TextureSource source) {
        this.source = source;
    }

    /** The model's texture for a face kind ({@link BlockColors#TOP}, SIDE or BOTTOM); empty when it can't tell. */
    Optional<Ref> texture(BlockState state, int kind) {
        Ref[] refs = cache.computeIfAbsent(state.namespace() + ":" + state.name() + state.props(), k -> {
            try {
                return resolve(state);
            } catch (RuntimeException e) {
                // A malformed blockstate or model never fails a render: guess by name instead.
                return new Ref[3];
            }
        });
        return Optional.ofNullable(refs[kind]);
    }

    private Ref[] resolve(BlockState state) {
        Ref[] out = new Ref[3];
        Optional<String> blockstate = source.json(state.namespace(), "blockstates/" + state.name());
        if (blockstate.isEmpty()) {
            return out;
        }
        String modelId = model(JsonParser.parseString(blockstate.get()).getAsJsonObject(), state);
        if (modelId == null) {
            return out;
        }
        Map<String, String> textures = new HashMap<>();
        JsonObject elementFaces = null;
        Ref model = Ref.parse(modelId);
        for (int depth = 0; model != null && depth <= MAX_PARENTS; depth++) {
            Optional<String> json = source.json(model.namespace(), "models/" + model.path());
            if (json.isEmpty()) {
                break; // builtin model or a parent outside the roots: use what the chain gave so far
            }
            JsonObject m = JsonParser.parseString(json.get()).getAsJsonObject();
            if (m.has("textures")) {
                // A child's textures win over its parent's.
                m.getAsJsonObject("textures").entrySet().forEach(e -> {
                    if (e.getValue().isJsonPrimitive()) {
                        textures.putIfAbsent(e.getKey(), e.getValue().getAsString());
                    }
                });
            }
            if (elementFaces == null && m.has("elements") && !m.getAsJsonArray("elements").isEmpty()) {
                JsonObject first = m.getAsJsonArray("elements").get(0).getAsJsonObject();
                elementFaces = first.has("faces") ? first.getAsJsonObject("faces") : new JsonObject();
            }
            model = m.has("parent") ? Ref.parse(m.get("parent").getAsString()) : null;
        }
        for (int kind = 0; kind < 3; kind++) {
            for (String key : KEYS_FIRST.get(kind)) {
                if (out[kind] == null && textures.containsKey(key)) {
                    out[kind] = lookUp(textures.get(key), textures);
                }
            }
            String face = ELEMENT_FACE[kind];
            if (out[kind] == null && elementFaces != null && elementFaces.has(face) && elementFaces.getAsJsonObject(face).has("texture")) {
                out[kind] = lookUp(elementFaces.getAsJsonObject(face).get("texture").getAsString(), textures);
            }
            for (String key : KEYS.get(kind)) {
                if (out[kind] == null && textures.containsKey(key)) {
                    out[kind] = lookUp(textures.get(key), textures);
                }
            }
        }
        return out;
    }

    /** The model id of the variant whose properties match the state, else the first variant or multipart part. */
    private static String model(JsonObject blockstate, BlockState state) {
        if (blockstate.has("variants")) {
            JsonObject variants = blockstate.getAsJsonObject("variants");
            JsonElement chosen = null;
            for (Map.Entry<String, JsonElement> variant : variants.entrySet()) {
                if (chosen == null) {
                    chosen = variant.getValue();
                }
                if (matches(variant.getKey(), state)) {
                    chosen = variant.getValue();
                    break;
                }
            }
            return modelOf(chosen);
        }
        if (blockstate.has("multipart") && !blockstate.getAsJsonArray("multipart").isEmpty()) {
            JsonObject part = blockstate.getAsJsonArray("multipart").get(0).getAsJsonObject();
            return modelOf(part.get("apply"));
        }
        return null;
    }

    /** {@code facing=east,half=lower}: each pair the state has must be equal; pairs the state lacks don't count. */
    private static boolean matches(String key, BlockState state) {
        for (String pair : key.split(",")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String have = state.props().get(pair.substring(0, eq));
                if (have != null && !have.equals(pair.substring(eq + 1))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** A variant is one model object or a weighted list of them; the first counts. */
    private static String modelOf(JsonElement variant) {
        if (variant == null) {
            return null;
        }
        JsonElement one = variant.isJsonArray() ? variant.getAsJsonArray().get(0) : variant;
        return one.getAsJsonObject().has("model") ? one.getAsJsonObject().get("model").getAsString() : null;
    }

    /** Follows {@code #name} references (at most {@value #MAX_PARENTS} hops) to a texture id. */
    private static Ref lookUp(String value, Map<String, String> textures) {
        for (int hops = 0; value != null && value.startsWith("#") && hops <= MAX_PARENTS; hops++) {
            value = textures.get(value.substring(1));
        }
        return value == null || value.startsWith("#") ? null : Ref.parse(value);
    }
}
