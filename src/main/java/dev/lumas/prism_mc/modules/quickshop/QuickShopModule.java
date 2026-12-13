package dev.lumas.prism_mc.modules.quickshop;

import dev.lumas.prism_mc.core.ExtensionModule;

public final class QuickShopModule extends ExtensionModule {

    public static final String PLUGIN_NAME = "QuickShop-Hikari";

    public QuickShopModule() {
        super("quickshop-logging");
    }

    @Override
    protected void onEnable() {
        register(new ShopActors());
        register(new QuickShopListener(context().prism()));
    }

    @Override
    protected void onDisable() {
        ShopActors.clearThread();
    }
}
