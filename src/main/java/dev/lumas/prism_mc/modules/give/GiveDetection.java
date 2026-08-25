package dev.lumas.prism_mc.modules.give;

import dev.lumas.prism_mc.modules.give.ledger.ItemKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public record GiveDetection(Player player, ItemKey item, int amount) {

    public ItemStack stack() {
        return item.toStack(amount);
    }
}
