package dev.lumas.prism_mc.prism;

import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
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
}
