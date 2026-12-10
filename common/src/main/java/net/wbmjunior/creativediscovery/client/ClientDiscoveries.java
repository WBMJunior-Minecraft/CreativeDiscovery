package net.wbmjunior.creativediscovery.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.wbmjunior.creativediscovery.network.DiscoveriesPayload;

import java.util.HashSet;
import java.util.Set;

/**
 * What the server says this player has discovered. Until a server with the mod says so,
 * nothing is hidden, so singleplayer worlds and servers without the mod work as usual.
 * Runs on the client's main thread only.
 */
public final class ClientDiscoveries {
    private static final Set<String> DISCOVERED = new HashSet<>();
    private static boolean active;

    /** The creative screen that is open, if any, so it can update while it's showing. */
    private static Refreshable openScreen;

    private ClientDiscoveries() {}

    public interface Refreshable {
        void creativediscovery$refresh();
    }

    public static void handle(DiscoveriesPayload payload) {
        if (payload.replace()) DISCOVERED.clear();
        DISCOVERED.addAll(payload.itemIds());
        active = payload.enabled();
        if (openScreen != null) openScreen.creativediscovery$refresh();
    }

    public static void clear() {
        DISCOVERED.clear();
        active = false;
        openScreen = null;
    }

    public static boolean active() {
        return active;
    }

    public static int count() {
        return DISCOVERED.size();
    }

    public static boolean shows(ItemStack stack) {
        if (!active || stack.isEmpty()) return true;
        return DISCOVERED.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    public static void setOpenScreen(Refreshable screen) {
        openScreen = screen;
    }

    public static void screenClosed(Refreshable screen) {
        if (openScreen == screen) openScreen = null;
    }
}
