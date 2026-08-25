package dev.lumas.prism_mc.modules.teleport;

import dev.lumas.prism_mc.prism.PrismService;
import io.canvasmc.canvas.event.EntityTeleportAsyncEvent;
import java.util.Locale;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.prism_mc.prism.api.actions.Action;
import org.prism_mc.prism.api.actions.metadata.Metadata;
import org.prism_mc.prism.api.actions.types.ActionType;
import org.prism_mc.prism.paper.api.activities.PaperActivity;

final class TeleportListener implements Listener {

    private static final String ACTION_KEY = "player-teleport";

    private final PrismService prism;
    private final ActionType actionType;

    TeleportListener(PrismService prism) {
        this.prism = prism;
        this.actionType = prism.requireAction(ACTION_KEY);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityTeleportAsync(EntityTeleportAsyncEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Location to = event.getTo();

        String descriptor = "to unknown";
        if (to != null && to.getWorld() != null) {
            descriptor = String.format(
                "%s %d,%d,%d (%s)",
                to.getWorld().getName(),
                to.getBlockX(),
                to.getBlockY(),
                to.getBlockZ(),
                event.getType().name().toLowerCase(Locale.ROOT)
            );
        }

        Metadata metadata = Metadata.builder()
            .using(event.getCause().name().toLowerCase(Locale.ROOT))
            .build();

        Action action = prism.actionFactory().createGenericAction(actionType, descriptor, metadata);

        prism.record(PaperActivity.builder()
            .action(action)
            .location(event.getFrom())
            .cause(player)
            .build());
    }
}
