package dev.lumas.prism_mc.modules.trash;

import dev.lumas.prism_mc.Settings;
import dev.lumas.prism_mc.core.ExtensionModule;
import dev.lumas.prism_mc.modules.trash.essentials.EssentialsDisposalListener;
import dev.lumas.prism_mc.modules.trash.nexo.NexoDisposalListener;
import org.bukkit.plugin.PluginManager;

public final class TrashModule extends ExtensionModule {

    private TrashTracker tracker;

    public TrashModule() {
        super("trash-logging");
    }

    @Override
    protected void onEnable() {
        PluginManager plugins = context().plugin().getServer().getPluginManager();

        boolean essentials = Settings.Trash.ESSENTIALS && plugins.isPluginEnabled("Essentials");
        boolean nexo = Settings.Trash.NEXO && plugins.isPluginEnabled("Nexo");

        if (!essentials && !nexo) {
            context().logger().info("Trash logging: neither Essentials nor Nexo is enabled, nothing to watch.");
            return;
        }

        tracker = new TrashTracker(new TrashRecorder(context().prism()));
        register(tracker);

        if (essentials) {
            register(new EssentialsDisposalListener(tracker));
        }

        if (nexo) {
            register(new NexoDisposalListener(tracker));
        }
    }

    @Override
    protected void onDisable() {
        if (tracker != null) {
            tracker.shutdown();
            tracker = null;
        }
    }
}
