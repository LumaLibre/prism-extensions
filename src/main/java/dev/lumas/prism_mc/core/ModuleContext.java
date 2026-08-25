package dev.lumas.prism_mc.core;

import dev.lumas.prism_mc.prism.PrismService;
import java.util.logging.Logger;
import org.bukkit.plugin.java.JavaPlugin;

public record ModuleContext(JavaPlugin plugin, PrismService prism) {

    public Logger logger() {
        return plugin.getLogger();
    }
}
