package dev.lumas.prism_mc.modules.give.listener;

import dev.lumas.prism_mc.modules.give.GiveDetector;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BundleMeta;

public final class InventoryAcquisitionListener implements Listener {

    private final GiveDetector detector;

    public InventoryAcquisitionListener(GiveDetector detector) {
        this.detector = detector;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player) {
            detector.credit(player, event.getItem().getItemStack());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        // neither declares its own handler list, so both dispatch through here
        if (event instanceof CraftItemEvent || event instanceof InventoryCreativeEvent) {
            detector.suppress(player);
            return;
        }

        // bundle contents live in item meta, outside the tally, and the bundle's own key changes
        // as its contents do - two phantom gains from one click
        if (isBundle(event.getCurrentItem()) || isBundle(event.getCursor())) {
            detector.suppress(player);
            return;
        }

        detector.credit(player, event.getCurrentItem());
        detector.credit(player, event.getCursor());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        event.getNewItems().values().forEach(stack -> detector.credit(player, stack));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMoveItem(InventoryMoveItemEvent event) {
        if (event.getDestination().getHolder() instanceof Player player) {
            detector.credit(player, event.getItem());
        }
    }

    private static boolean isBundle(ItemStack stack) {
        return stack != null && stack.hasItemMeta() && stack.getItemMeta() instanceof BundleMeta;
    }
}
