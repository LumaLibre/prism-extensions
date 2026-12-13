package dev.lumas.prism_mc.prism;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.prism_mc.prism.api.actions.Action;
import org.prism_mc.prism.api.actions.types.ActionResultType;
import org.prism_mc.prism.api.actions.types.ActionType;
import org.prism_mc.prism.api.activities.Activity;
import org.prism_mc.prism.paper.api.PrismPaperApi;
import org.prism_mc.prism.paper.api.actions.PrismPaperActionFactory;

public final class PrismService {

    private final PrismPaperApi api;

    private PrismService(PrismPaperApi api) {
        this.api = api;
    }

    public static PrismService lookup() {
        RegisteredServiceProvider<PrismPaperApi> registration = Bukkit.getServicesManager()
            .getRegistration(PrismPaperApi.class);

        return registration == null ? null : new PrismService(registration.getProvider());
    }

    public PrismPaperApi api() {
        return api;
    }

    public PrismPaperActionFactory actionFactory() {
        return api.actionFactory();
    }

    public ActionType requireAction(String key) {
        return api.actionTypeRegistry()
            .actionType(key)
            .orElseThrow(() -> new IllegalStateException("Prism has no action type '" + key + "'."));
    }

    public ActionType itemAction(String key, ActionResultType resultType, boolean reversible, String pastTense) {
        return api.actionTypeRegistry()
            .actionType(key)
            .orElseGet(() -> api.actionTypeRegistry().registerItemAction(key, resultType, reversible, pastTense));
    }

    public ActionType genericAction(String key, String pastTense) {
        return api.actionTypeRegistry()
            .actionType(key)
            .orElseGet(() -> api.actionTypeRegistry().registerGenericAction(key, pastTense));
    }

    public void record(Activity activity) {
        api.recordingService().addToQueue(activity);
    }

    // prism's item quantity column is an unsigned short
    public static final int MAX_ITEM_QUANTITY = 65_535;

    // Circumvent NBTAPI failing to serialize an ItemStack with a quantity above 99
    public Action itemAction(ActionType type, ItemStack item, int quantity, String descriptor) {
        int amount = Math.clamp(quantity, 1, MAX_ITEM_QUANTITY);
        ItemStack stack = item.asOne();
        Action action = descriptor == null
            ? actionFactory().createItemAction(type, stack)
            : actionFactory().createItemAction(type, stack, 1, descriptor);
        stack.setAmount(amount);
        return action;
    }
}
