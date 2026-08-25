package dev.lumas.prism_mc.modules.item;

import dev.lumas.prism_mc.prism.PrismService;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.prism_mc.prism.api.actions.Action;
import org.prism_mc.prism.api.actions.types.ActionType;
import org.prism_mc.prism.paper.api.activities.PaperActivity;

final class ItemLifecycleRecorder {

    private static final String DESPAWN_ACTION = "item-despawn";
    private static final String DESTROY_ACTION = "item-destroy";
    private static final String DESPAWN_CAUSE = "age";

    private final PrismService prism;
    private final ActionType despawnAction;
    private final ActionType destroyAction;
    private final boolean skipAirtagged;

    ItemLifecycleRecorder(PrismService prism, boolean skipAirtagged) {
        this.prism = prism;
        this.despawnAction = prism.requireAction(DESPAWN_ACTION);
        this.destroyAction = prism.requireAction(DESTROY_ACTION);
        this.skipAirtagged = skipAirtagged;
    }

    void despawned(Item item, Location location) {
        record(despawnAction, item, location, DESPAWN_CAUSE);
    }

    void destroyed(Item item, Location location, Object cause) {
        record(destroyAction, item, location, cause);
    }

    private void record(ActionType type, Item item, Location location, Object cause) {
        ItemStack stack = item.getItemStack();
        if (stack.getType().isAir()) {
            return;
        }
        if (skipAirtagged && Airtags.isTagged(stack)) {
            return;
        }

        Action action = prism.actionFactory().createItemAction(type, stack);

        prism.record(PaperActivity.builder()
            .action(action)
            .location(location)
            .cause(cause)
            .build());
    }
}
