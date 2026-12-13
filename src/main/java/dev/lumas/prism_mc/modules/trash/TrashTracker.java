package dev.lumas.prism_mc.modules.trash;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;

public final class TrashTracker implements Listener {

    private final TrashRecorder recorder;
    private final Map<UUID, Expectation> expected = new ConcurrentHashMap<>();
    private final Map<UUID, Session> open = new ConcurrentHashMap<>();

    TrashTracker(TrashRecorder recorder) {
        this.recorder = recorder;
    }

    public void expect(Player player, TrashSource source, Location location, long ttlMillis) {
        expected.put(player.getUniqueId(), new Expectation(source, location, now() + ttlMillis));
    }

    public void unexpect(Player player, TrashSource source) {
        expected.computeIfPresent(player.getUniqueId(), (id, pending) -> pending.source() == source ? null : pending);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        Expectation pending = expected.remove(player.getUniqueId());
        if (pending == null || pending.hasExpired(now())) {
            return;
        }

        Inventory inventory = event.getInventory();
        if (pending.source().matches(player, inventory)) {
            open.put(player.getUniqueId(), new Session(inventory, pending.location()));
        }
    }

    // LOWEST because nexo clears its disposal gui from its own close handler
    @EventHandler(priority = EventPriority.LOWEST)
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        Session session = open.get(player.getUniqueId());
        if (session == null || session.inventory() != event.getInventory()) {
            return;
        }

        open.remove(player.getUniqueId());
        recorder.trashed(player, session.inventory(), session.locationOr(player));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        // the close event for an open trash menu fires before this
        expected.remove(event.getPlayer().getUniqueId());
        open.remove(event.getPlayer().getUniqueId());
    }

    void shutdown() {
        expected.clear();
        open.clear();
    }

    private static long now() {
        return System.nanoTime() / 1_000_000L;
    }

    private record Expectation(TrashSource source, Location location, long expiresAt) {
        private boolean hasExpired(long now) {
            return now > expiresAt;
        }
    }

    private record Session(Inventory inventory, Location location) {
        private Location locationOr(Player player) {
            return location != null ? location : player.getLocation();
        }
    }
}
