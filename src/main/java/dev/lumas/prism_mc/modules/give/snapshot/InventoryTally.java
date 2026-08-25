package dev.lumas.prism_mc.modules.give.snapshot;

import dev.lumas.prism_mc.modules.give.ledger.ItemKey;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class InventoryTally {

    private InventoryTally() {}

    public static Map<ItemKey, Integer> of(Player player) {
        Map<ItemKey, Integer> tally = new HashMap<>();
        for (ItemStack stack : player.getInventory().getContents()) {
            add(tally, stack);
        }
        add(tally, player.getItemOnCursor());
        return tally;
    }

    public static Map<ItemKey, Integer> gains(Map<ItemKey, Integer> before, Map<ItemKey, Integer> after) {
        Map<Material, Integer> budgets = materialGains(before, after);
        if (budgets.isEmpty()) {
            return Map.of();
        }

        Map<ItemKey, Integer> gains = new HashMap<>();
        after.forEach((key, count) -> {
            int delta = count - before.getOrDefault(key, 0);
            if (delta <= 0) {
                return;
            }

            int budget = budgets.getOrDefault(key.material(), 0);
            int reportable = Math.min(delta, budget);
            if (reportable > 0) {
                budgets.put(key.material(), budget - reportable);
                gains.put(key, reportable);
            }
        });
        return gains;
    }

    private static Map<Material, Integer> materialGains(Map<ItemKey, Integer> before, Map<ItemKey, Integer> after) {
        Map<Material, Integer> deltas = new HashMap<>();
        after.forEach((key, count) -> deltas.merge(key.material(), count, Integer::sum));
        before.forEach((key, count) -> deltas.merge(key.material(), -count, Integer::sum));
        deltas.values().removeIf(delta -> delta <= 0);
        return deltas;
    }

    private static void add(Map<ItemKey, Integer> tally, ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return;
        }
        tally.merge(ItemKey.of(stack), stack.getAmount(), Integer::sum);
    }
}
