package dev.lumas.prism_mc.core;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

public abstract class ExtensionModule {

    private final String name;
    private final List<Listener> listeners = new ArrayList<>();
    private ModuleContext context;

    protected ExtensionModule(String name) {
        this.name = name;
    }

    public final String name() {
        return name;
    }

    protected final ModuleContext context() {
        return context;
    }

    protected abstract void onEnable() throws Exception;

    protected void onDisable() {}

    protected final void register(Listener listener) {
        context.plugin().getServer().getPluginManager().registerEvents(listener, context.plugin());
        listeners.add(listener);
    }

    final void start(ModuleContext moduleContext) throws Exception {
        this.context = moduleContext;
        onEnable();
    }

    final void stop() {
        try {
            onDisable();
        } finally {
            listeners.forEach(HandlerList::unregisterAll);
            listeners.clear();
        }
    }
}
