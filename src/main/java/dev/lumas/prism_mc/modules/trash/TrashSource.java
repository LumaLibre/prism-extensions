package dev.lumas.prism_mc.modules.trash;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

public enum TrashSource {

    // /disposal is a 36 slot chest inventory owned by the player who opened it
    ESSENTIALS {
        @Override
        boolean matches(Player player, Inventory inventory) {
            return inventory.getType() == InventoryType.CHEST
                && inventory.getSize() == 36
                && player.equals(inventory.getHolder(false));
        }
    },

    // only used while nexo's own interact handler runs, so whatever opens then is the disposal gui
    NEXO {
        @Override
        boolean matches(Player player, Inventory inventory) {
            return true;
        }
    };

    abstract boolean matches(Player player, Inventory inventory);
}
