package net.wbmjunior.creativediscovery;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.wbmjunior.creativediscovery.data.UnlockStore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Used only by the build server: when CD_SELFTEST is set, the server checks that the creative-slot
 * hook landed and that discoveries save and load, then plays the challenge settings out with a test
 * player (see {@link PlayTest}), logs the result and shuts down. Normal servers never run it.
 */
final class SelfTest {
    private SelfTest() {}

    static boolean enabled() {
        return System.getenv("CD_SELFTEST") != null;
    }

    /** Stop waiting after this long, so a stuck test fails instead of hanging the build. */
    private static final int MAX_TICKS = 20 * 120;

    private static List<String> failures;
    private static PlayTest playTest;
    private static int ticks;

    static void run(MinecraftServer server) {
        failures = new ArrayList<>();
        try {
            check(failures, "net.minecraft.server.network.ServerGamePacketListenerImpl", "checkDiscovered");
            check(failures, "net.minecraft.world.entity.player.Player", "fallDamage");
            check(failures, "net.minecraft.world.entity.EntitySelector", "hurtableCreative");
            if (classExists("net.fabricmc.loader.api.FabricLoader")) {
                check(failures, "net.minecraft.server.level.ServerPlayer", "beforeDeathDrops");
            }

            UUID tester = new UUID(1L, 2L);
            String oak = "minecraft:oak_log";
            if (!BuiltInRegistries.ITEM.containsKey(Identifier.parse(oak))) failures.add("no oak_log in the item registry");
            if (!Discovery.id(BuiltInRegistries.ITEM.getValue(Identifier.parse(oak))).equals(oak)) failures.add("item id");
            UnlockStore.reset(tester);
            if (UnlockStore.has(tester, oak)) failures.add("reset kept an item");
            if (!UnlockStore.add(tester, oak)) failures.add("add");
            if (UnlockStore.add(tester, oak)) failures.add("add twice");
            UnlockStore.save();
            UnlockStore.close();
            UnlockStore.open(server);
            if (!UnlockStore.has(tester, oak)) failures.add("discoveries were not saved");
            if (Discovery.totalItems() < 1000) failures.add("only " + Discovery.totalItems() + " items");
            UnlockStore.reset(tester);
            UnlockStore.save();
            playTest = new PlayTest(server, failures);
        } catch (Throwable t) {
            CreativeDiscovery.LOG.error("Self-test error", t);
            failures.add(t.toString());
            finish(server);
        }
    }

    /** Runs every server tick while the self-test is on. */
    static void tick(MinecraftServer server) {
        if (playTest == null) return;
        playTest.tick();
        if (playTest.finished()) {
            playTest = null;
            finish(server);
        } else if (++ticks > MAX_TICKS) {
            failures.add("play test took longer than " + MAX_TICKS + " ticks");
            playTest = null;
            finish(server);
        }
    }

    private static void finish(MinecraftServer server) {
        if (failures.isEmpty()) {
            CreativeDiscovery.LOG.info("CD SELFTEST PASSED");
        } else {
            CreativeDiscovery.LOG.error("CD SELFTEST FAILED: {}", failures);
        }
        server.halt(false);
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static void check(List<String> failures, String className, String handler) throws ClassNotFoundException {
        for (Method method : Class.forName(className).getDeclaredMethods()) {
            if (method.getName().contains(handler)) return;
        }
        failures.add(className + " " + handler);
    }
}
