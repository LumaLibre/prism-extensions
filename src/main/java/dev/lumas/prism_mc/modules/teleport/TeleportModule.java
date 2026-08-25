package dev.lumas.prism_mc.modules.teleport;

import dev.lumas.prism_mc.core.ExtensionModule;

public final class TeleportModule extends ExtensionModule {

    public TeleportModule() {
        super("teleport-logging");
    }

    @Override
    protected void onEnable() {
        register(new TeleportListener(context().prism()));
    }
}
