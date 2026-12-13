package dev.lumas.prism_mc.modules.quickshop;

import java.util.UUID;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

final class ShopActors implements Listener {

    private static final long WINDOW_NANOS = 250_000_000L;

    private static final ThreadLocal<long[]> LAST = new ThreadLocal<>();

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        mark(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        mark(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent event) {
        HumanEntity clicker = event.getWhoClicked();
        mark(clicker.getUniqueId());
    }

    static UUID current() {
        long[] last = LAST.get();
        if (last == null || System.nanoTime() - last[2] > WINDOW_NANOS) {
            return null;
        }
        return new UUID(last[0], last[1]);
    }

    private static void mark(UUID uuid) {
        long[] last = LAST.get();
        if (last == null) {
            last = new long[3];
            LAST.set(last);
        }
        last[0] = uuid.getMostSignificantBits();
        last[1] = uuid.getLeastSignificantBits();
        last[2] = System.nanoTime();
    }

    static void clearThread() {
        LAST.remove();
    }
}
