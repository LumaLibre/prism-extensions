package dev.lumas.prism_mc.modules.trash.essentials;

import dev.lumas.prism_mc.modules.trash.TrashSource;
import dev.lumas.prism_mc.modules.trash.TrashTracker;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public final class EssentialsDisposalListener implements Listener {

    private static final String PLUGIN_NAME = "Essentials";
    private static final String COMMAND_NAME = "disposal";

    // the command runs right after this event, so the inventory opens within the same tick
    private static final long EXPECT_TTL_MILLIS = 1_000L;

    private final TrashTracker tracker;

    public EssentialsDisposalListener(TrashTracker tracker) {
        this.tracker = tracker;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (isDisposal(event.getMessage())) {
            tracker.expect(event.getPlayer(), TrashSource.ESSENTIALS, null, EXPECT_TTL_MILLIS);
        }
    }

    // resolve through the command map so we catch every alias
    private static boolean isDisposal(String message) {
        if (message.length() < 2 || message.charAt(0) != '/') {
            return false;
        }

        int end = message.indexOf(' ');
        String label = message.substring(1, end == -1 ? message.length() : end);

        Command command = Bukkit.getCommandMap().getCommand(label);
        return command instanceof PluginIdentifiableCommand owned
            && PLUGIN_NAME.equals(owned.getPlugin().getName())
            && COMMAND_NAME.equalsIgnoreCase(command.getName());
    }
}
