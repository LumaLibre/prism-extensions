package dev.lumas.prism_mc.modules.item;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

final class Airtags {

    private static final String NAMESPACE = "prism";

    private Airtags() {}

    static boolean isTagged(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return false;
        }

        for (NamespacedKey key : meta.getPersistentDataContainer().getKeys()) {
            if (NAMESPACE.equals(key.getNamespace())) {
                return true;
            }
        }
        return false;
    }
}
