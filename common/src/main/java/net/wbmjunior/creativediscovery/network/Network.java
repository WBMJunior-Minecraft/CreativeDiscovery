package net.wbmjunior.creativediscovery.network;

import net.minecraft.server.level.ServerPlayer;

/** The loader-specific part of sending a packet. Each loader module sets {@link #INSTANCE} when it starts. */
public interface Network {
    /** True if the player's game has this mod and can take the packet. Players without it still play by the rules. */
    boolean canReceive(ServerPlayer player);

    void send(ServerPlayer player, DiscoveriesPayload payload);

    Network NONE = new Network() {
        @Override
        public boolean canReceive(ServerPlayer player) {
            return false;
        }

        @Override
        public void send(ServerPlayer player, DiscoveriesPayload payload) {}
    };

    final class Holder {
        public static Network instance = NONE;

        private Holder() {}
    }
}
