package dev.lumas.prism_mc.modules.item;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemDespawnEvent;

final class ItemDespawnListener implements Listener {

    private final ItemLifecycleRecorder recorder;

    ItemDespawnListener(ItemLifecycleRecorder recorder) {
        this.recorder = recorder;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemDespawn(ItemDespawnEvent event) {
        recorder.despawned(event.getEntity(), event.getLocation());
    }
}
