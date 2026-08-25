package dev.lumas.prism_mc.modules.item;

import dev.lumas.prism_mc.Settings;
import dev.lumas.prism_mc.core.ExtensionModule;

public final class ItemLifecycleModule extends ExtensionModule {

    public ItemLifecycleModule() {
        super("item-lifecycle");
    }

    @Override
    protected void onEnable() {
        ItemLifecycleRecorder recorder = new ItemLifecycleRecorder(
            context().prism(),
            Settings.Items.SKIP_AIRTAGGED
        );

        if (Settings.Items.DESPAWN) {
            register(new ItemDespawnListener(recorder));
        }

        if (Settings.Items.DESTROY) {
            register(new ItemDestroyListener(recorder));
        }
    }
}
