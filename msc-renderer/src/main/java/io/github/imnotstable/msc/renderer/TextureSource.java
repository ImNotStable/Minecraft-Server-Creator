package io.github.imnotstable.msc.renderer;

import java.awt.image.BufferedImage;
import java.util.Optional;

/** Where block textures come from. The renderer falls back to its colour table when one is missing. */
@FunctionalInterface
public interface TextureSource {
    /**
     * Looks up a texture.
     *
     * @param namespace for example {@code minecraft}
     * @param path      path below {@code textures/} without extension, for example {@code block/stone}
     */
    Optional<BufferedImage> texture(String namespace, String path);

    /**
     * Reads a JSON file of a pack, such as a blockstate or a model; empty when there is none. The default has none.
     *
     * @param namespace for example {@code minecraft}
     * @param path      path below {@code assets/<namespace>/} without extension, for example {@code models/block/stone}
     */
    default Optional<String> json(String namespace, String path) {
        return Optional.empty();
    }

    /**
     * A value that changes when the textures may have changed. The renderer keeps what it looked up until this
     * changes. The default never changes, for sources whose textures are fixed.
     */
    default long stamp() {
        return 0;
    }

    /** No textures: every block is drawn with its table colour. */
    static TextureSource none() {
        return (namespace, path) -> Optional.empty();
    }
}
