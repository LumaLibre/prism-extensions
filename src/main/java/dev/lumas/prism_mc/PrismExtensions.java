package dev.lumas.prism_mc;

import dev.lumas.prism_mc.core.ModuleManager;
import dev.lumas.prism_mc.modules.give.GiveDetectionModule;
import dev.lumas.prism_mc.modules.item.ItemLifecycleModule;
import dev.lumas.prism_mc.modules.jobs.JobsModule;
import dev.lumas.prism_mc.modules.quickshop.QuickShopModule;
import dev.lumas.prism_mc.modules.teleport.TeleportModule;
import dev.lumas.prism_mc.modules.trash.TrashModule;
import dev.lumas.prism_mc.prism.PrismService;
import org.bukkit.plugin.java.JavaPlugin;

public final class PrismExtensions extends JavaPlugin {

    private ModuleManager modules;

    @Override
    public void onEnable() {
        PrismService prism = PrismService.lookup();
        if (prism == null) {
            getLogger().severe("Prism's API is not registered - is prism installed and enabled? Disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        modules = new ModuleManager(this, prism);

        if (Settings.TELEPORT_LOGGING) {
            modules.enable(new TeleportModule());
        }

        if (Settings.GIVE_DETECTION) {
            modules.enable(new GiveDetectionModule());
        }

        if (Settings.ITEM_LIFECYCLE) {
            modules.enable(new ItemLifecycleModule());
        }

        if (Settings.TRASH_LOGGING) {
            modules.enable(new TrashModule());
        }

        if (Settings.JOBS_LOGGING && getServer().getPluginManager().isPluginEnabled(JobsModule.PLUGIN_NAME)) {
            modules.enable(new JobsModule());
        }

        if (Settings.QUICKSHOP_LOGGING && getServer().getPluginManager().isPluginEnabled(QuickShopModule.PLUGIN_NAME)) {
            modules.enable(new QuickShopModule());
        }
    }

    @Override
    public void onDisable() {
        if (modules != null) {
            modules.disableAll();
            modules = null;
        }
    }
}
