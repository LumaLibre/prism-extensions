package dev.lumas.prism_mc.modules.give;

import dev.lumas.prism_mc.Settings;
import dev.lumas.prism_mc.modules.give.ledger.CreditLedger;
import dev.lumas.prism_mc.modules.give.snapshot.InventoryWatcher;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class GiveDetector {

    private final Plugin plugin;
    private final GiveHandler handler;
    private final Map<UUID, Tracked> tracked = new ConcurrentHashMap<>();

    public GiveDetector(Plugin plugin, GiveHandler handler) {
        this.plugin = plugin;
        this.handler = handler;
    }

    public void track(Player player) {
        tracked.computeIfAbsent(player.getUniqueId(), id -> Tracked.start(plugin, player, handler));
    }

    public void forget(Player player) {
        Tracked previous = tracked.remove(player.getUniqueId());
        if (previous != null) {
            previous.cancel();
        }
    }

    public void credit(Player player, ItemStack stack) {
        Tracked entry = tracked.get(player.getUniqueId());
        if (entry != null) {
            entry.ledger().deposit(stack);
        }
    }

    public void suppress(Player player) {
        Tracked entry = tracked.get(player.getUniqueId());
        if (entry != null) {
            entry.ledger().suppress();
        }
    }

    public void rebaseline(Player player) {
        Tracked entry = tracked.get(player.getUniqueId());
        if (entry != null) {
            entry.watcher().requestRebaseline();
        }
    }

    public void refresh(Player player, GameMode mode) {
        if (Settings.Give.IGNORE_CREATIVE && isUntracked(mode)) {
            forget(player);
        } else {
            track(player);
            rebaseline(player);
        }
    }

    public void shutdown() {
        tracked.values().forEach(Tracked::cancel);
        tracked.clear();
    }

    private static boolean isUntracked(GameMode mode) {
        return mode == GameMode.CREATIVE || mode == GameMode.SPECTATOR;
    }

    private record Tracked(CreditLedger ledger, InventoryWatcher watcher, ScheduledTask task) {
        private static Tracked start(Plugin plugin, Player player, GiveHandler handler) {
            CreditLedger ledger = new CreditLedger(Settings.Give.CREDIT_TTL_MILLIS);
            InventoryWatcher watcher = new InventoryWatcher(player, ledger, handler);

            // stagger so players don't all snapshot on the same tick
            long delay = Math.floorMod(player.getUniqueId().hashCode(), Settings.Give.INTERVAL_TICKS) + 1L;

            ScheduledTask task = player.getScheduler().runAtFixedRate(
                plugin,
                ignored -> watcher.tick(),
                null,
                delay,
                Settings.Give.INTERVAL_TICKS
            );

            return new Tracked(ledger, watcher, task);
        }

        private void cancel() {
            if (task != null) {
                task.cancel();
            }
        }
    }
}
