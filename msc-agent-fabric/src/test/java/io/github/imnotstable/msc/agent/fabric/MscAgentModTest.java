package io.github.imnotstable.msc.agent.fabric;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.agent.vanilla.Loader;
import java.lang.reflect.Proxy;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ModMetadata;
import org.junit.jupiter.api.Test;

class MscAgentModTest {
    @Test
    void namesFabricWhenQuiltIsAbsent() {
        Loader loader = MscAgentMod.loader(FabricLoader.getInstance());
        assertThat(loader.platform()).isEqualTo("fabric");
        assertThat(loader.version()).isNotEqualTo("unknown");
    }

    /** Quilt Loader also answers to fabricloader (reporting a Fabric version), so it must be named first. */
    @Test
    void namesQuiltWhenQuiltLoaderIsPresent() {
        FabricLoader quilt = proxy(FabricLoader.class, (method, args) -> method.equals("getModContainer")
                ? Optional.of(container(args[0].equals("quilt_loader") ? "0.30.2" : "0.19.5")) : null);
        Loader loader = MscAgentMod.loader(quilt);
        assertThat(loader.platform()).as("Quilt must not be reported as Fabric").isEqualTo("quilt");
        assertThat(loader.version()).isEqualTo("0.30.2");
    }

    private static ModContainer container(String version) {
        Version v = proxy(Version.class, (method, args) -> method.equals("getFriendlyString") ? version : null);
        ModMetadata meta = proxy(ModMetadata.class, (method, args) -> method.equals("getVersion") ? v : null);
        return proxy(ModContainer.class, (method, args) -> method.equals("getMetadata") ? meta : null);
    }

    private interface Answer {
        Object answer(String method, Object[] args);
    }

    private static <T> T proxy(Class<T> type, Answer answer) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (self, method, args) -> answer.answer(method.getName(), args)));
    }
}
