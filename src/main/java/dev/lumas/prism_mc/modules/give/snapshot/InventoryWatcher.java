package dev.lumas.prism_mc.modules.give.snapshot;

import dev.lumas.prism_mc.modules.give.GiveDetection;
import dev.lumas.prism_mc.modules.give.GiveHandler;
import dev.lumas.prism_mc.modules.give.ledger.CreditLedger;
import dev.lumas.prism_mc.modules.give.ledger.ItemKey;
import java.util.Map;
import org.bukkit.entity.Player;

public final class InventoryWatcher {

    private final Player player;
    private final CreditLedger ledger;
    private final GiveHandler handler;

    private Map<ItemKey, Integer> previous;
    private volatile boolean rebaseline = true;

    public InventoryWatcher(Player player, CreditLedger ledger, GiveHandler handler) {
        this.player = player;
        this.ledger = ledger;
        this.handler = handler;
    }

    public void tick() {
        Map<ItemKey, Integer> current = InventoryTally.of(player);

        if (rebaseline || previous == null) {
            previous = current;
            rebaseline = false;
            ledger.clear();
            return;
        }

        ledger.prune();

        for (Map.Entry<ItemKey, Integer> gain : InventoryTally.gains(previous, current).entrySet()) {
            int unexplained = ledger.spend(gain.getKey(), gain.getValue());
            if (unexplained > 0) {
                handler.onProgrammaticGive(new GiveDetection(player, gain.getKey(), unexplained));
            }
        }

        previous = current;
    }

    public void requestRebaseline() {
        rebaseline = true;
    }
}
