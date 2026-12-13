package dev.lumas.prism_mc.modules.trash;

import dev.lumas.prism_mc.prism.PrismService;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.prism_mc.prism.api.actions.Action;
import org.prism_mc.prism.api.actions.types.ActionResultType;
import org.prism_mc.prism.api.actions.types.ActionType;
import org.prism_mc.prism.paper.api.activities.PaperActivity;

final class TrashRecorder {

    private static final String ACTION_KEY = "item-trash";
    private static final String PAST_TENSE = "trashed";
    private static final ActionResultType RESULT_TYPE = ActionResultType.REMOVES;
    private static final boolean REVERSIBLE = false;

    private final PrismService prism;
    private final ActionType actionType;

    TrashRecorder(PrismService prism) {
        this.prism = prism;
        this.actionType = prism.itemAction(ACTION_KEY, RESULT_TYPE, REVERSIBLE, PAST_TENSE);
    }

    void trashed(Player player, Inventory inventory, Location location) {
        for (ItemStack stack : inventory.getContents()) {
            if (stack == null || stack.getType().isAir() || stack.getAmount() <= 0) {
                continue;
            }

            Action action = prism.actionFactory().createItemAction(actionType, stack.clone());

            prism.record(PaperActivity.builder()
                .action(action)
                .location(location)
                .cause(player)
                .build());
        }
    }
}
