package dev.lumas.prism_mc.modules.item;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityRemoveEvent;

final class ItemDestroyListener implements Listener {

    private static final Set<DamageCause> ENVIRONMENTAL = EnumSet.of(
        DamageCause.LAVA,
        DamageCause.FIRE,
        DamageCause.FIRE_TICK,
        DamageCause.CONTACT,
        DamageCause.VOID,
        DamageCause.BLOCK_EXPLOSION,
        DamageCause.ENTITY_EXPLOSION
    );

    private static final long CORRELATION_TTL_MILLIS = 1_000L;
    private static final int SWEEP_THRESHOLD = 512;

    private final ItemLifecycleRecorder recorder;
    private final Map<UUID, Damage> recentDamage = new ConcurrentHashMap<>();

    ItemDestroyListener(ItemLifecycleRecorder recorder) {
        this.recorder = recorder;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Item) || !ENVIRONMENTAL.contains(event.getCause())) {
            return;
        }

        if (recentDamage.size() > SWEEP_THRESHOLD) {
            sweep();
        }

        recentDamage.put(event.getEntity().getUniqueId(), new Damage(event.getCause(), now()));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityRemove(EntityRemoveEvent event) {
        if (!(event.getEntity() instanceof Item item)) {
            return;
        }

        Damage damage = recentDamage.remove(item.getUniqueId());

        Object cause = attribute(event.getCause(), damage);
        if (cause == null) {
            return;
        }

        recorder.destroyed(item, item.getLocation(), cause);
    }

    private static Object attribute(EntityRemoveEvent.Cause removal, Damage damage) {
        if (damage != null && !damage.hasExpired(now())) {
            return damage.cause();
        }

        // the void and explosions can remove an item with no damage event first
        return switch (removal) {
            case OUT_OF_WORLD -> DamageCause.VOID;
            case EXPLODE -> DamageCause.BLOCK_EXPLOSION;
            default -> null;
        };
    }

    private void sweep() {
        long now = now();
        recentDamage.values().removeIf(damage -> damage.hasExpired(now));
    }

    private static long now() {
        return System.nanoTime() / 1_000_000L;
    }

    private record Damage(DamageCause cause, long at) {
        private boolean hasExpired(long now) {
            return now - at > CORRELATION_TTL_MILLIS;
        }
    }
}
