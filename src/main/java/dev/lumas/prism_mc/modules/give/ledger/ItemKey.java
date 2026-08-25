package dev.lumas.prism_mc.modules.give.ledger;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public record ItemKey(ItemStack prototype) {

    public ItemKey {
        prototype = prototype.asOne();
    }

    public static ItemKey of(ItemStack stack) {
        return new ItemKey(stack);
    }

    public ItemStack toStack(int amount) {
        return prototype.asQuantity(amount);
    }

    public Material material() {
        return prototype.getType();
    }
}
