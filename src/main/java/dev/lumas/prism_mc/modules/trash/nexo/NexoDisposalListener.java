package dev.lumas.prism_mc.modules.trash.nexo;

import com.nexomc.nexo.api.events.custom_block.NexoBlockInteractEvent;
import com.nexomc.nexo.api.events.furniture.NexoFurnitureInteractEvent;
import com.nexomc.nexo.mechanics.storage.StorageMechanic;
import dev.lumas.prism_mc.modules.trash.TrashSource;
import dev.lumas.prism_mc.modules.trash.TrashTracker;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

// Nexo opens a disposal GUI while it's interact handler runs
public final class NexoDisposalListener implements Listener {

    private static final long EXPECT_TTL_MILLIS = 1_000L;

    private final TrashTracker tracker;

    public NexoDisposalListener(TrashTracker tracker) {
        this.tracker = tracker;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void beforeFurnitureInteract(NexoFurnitureInteractEvent event) {
        expectIfDisposal(event.getPlayer(), event.getMechanic().getStorage(), event.getBaseEntity().getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void afterFurnitureInteract(NexoFurnitureInteractEvent event) {
        tracker.unexpect(event.getPlayer(), TrashSource.NEXO);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void beforeBlockInteract(NexoBlockInteractEvent event) {
        expectIfDisposal(event.getPlayer(), event.getMechanic().storage(), event.getBlock().getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void afterBlockInteract(NexoBlockInteractEvent event) {
        tracker.unexpect(event.getPlayer(), TrashSource.NEXO);
    }

    private void expectIfDisposal(Player player, StorageMechanic storage, Location location) {
        if (storage != null && storage.isDisposal()) {
            tracker.expect(player, TrashSource.NEXO, location, EXPECT_TTL_MILLIS);
        }
    }
}
