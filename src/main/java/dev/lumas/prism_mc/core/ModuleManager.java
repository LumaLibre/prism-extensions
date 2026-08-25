package dev.lumas.prism_mc.core;

import dev.lumas.prism_mc.prism.PrismService;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.logging.Level;
import org.bukkit.plugin.java.JavaPlugin;

public final class ModuleManager {

    private final JavaPlugin plugin;
    private final PrismService prism;
    private final Deque<ExtensionModule> active = new ArrayDeque<>();

    public ModuleManager(JavaPlugin plugin, PrismService prism) {
        this.plugin = plugin;
        this.prism = prism;
    }

    public void enable(ExtensionModule module) {
        try {
            module.start(new ModuleContext(plugin, prism));
            active.push(module);
            plugin.getLogger().info("Enabled module '" + module.name() + "'.");
        } catch (Exception exception) {
            plugin.getLogger().log(Level.SEVERE, "Module '" + module.name() + "' failed to enable.", exception);
        }
    }

    public void disableAll() {
        for (Iterator<ExtensionModule> it = active.iterator(); it.hasNext(); ) {
            ExtensionModule module = it.next();
            try {
                module.stop();
            } catch (Exception exception) {
                plugin.getLogger().log(Level.WARNING, "Module '" + module.name() + "' failed to disable cleanly.", exception);
            }
            it.remove();
        }
    }
}
