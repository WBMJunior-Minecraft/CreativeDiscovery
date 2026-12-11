package net.wbmjunior.creativediscovery;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.creativediscovery.command.DiscoveryCommands;
import net.wbmjunior.creativediscovery.data.UnlockStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loader-independent entry points. The Fabric and NeoForge modules only forward their events here. */
public final class CreativeDiscovery {
    public static final String MOD_ID = "creativediscovery";
    public static final Logger LOG = LoggerFactory.getLogger("Creative Discovery");

    /** Save changed discoveries every 10 seconds. */
    private static final int SAVE_INTERVAL_TICKS = 200;

    private CreativeDiscovery() {}

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        DiscoveryCommands.register(dispatcher);
    }

    public static void onServerStarted(MinecraftServer server) {
        UnlockStore.open(server);
        if (SelfTest.enabled()) SelfTest.run(server);
    }

    public static void onServerStopped(MinecraftServer server) {
        UnlockStore.close();
    }

    public static void onPlayerJoin(ServerPlayer player) {
        Discovery.scan(player);
        Discovery.sync(player);
    }

    public static void onServerTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Discovery.scan(player);
            CreativeDamage.update(player);
        }
        if (server.getTickCount() % SAVE_INTERVAL_TICKS == 0) UnlockStore.saveIfDirty();
        if (SelfTest.enabled()) SelfTest.tick(server);
    }

    public static void onPlayerDeath(ServerPlayer player) {
        Discovery.onDeath(player);
    }
}
