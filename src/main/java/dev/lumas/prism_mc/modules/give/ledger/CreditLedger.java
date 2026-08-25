package dev.lumas.prism_mc.modules.give.ledger;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class CreditLedger {

    private final long ttlMillis;
    private final Map<ItemKey, Deque<Credit>> credits = new HashMap<>();
    private long suppressedUntil = Long.MIN_VALUE;

    public CreditLedger(long ttlMillis) {
        this.ttlMillis = ttlMillis;
    }

    public synchronized void deposit(ItemKey key, int amount) {
        if (amount <= 0) {
            return;
        }
        credits.computeIfAbsent(key, ignored -> new ArrayDeque<>()).addLast(new Credit(amount, now()));
    }

    public void deposit(org.bukkit.inventory.ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return;
        }
        deposit(ItemKey.of(stack), stack.getAmount());
    }

    public synchronized void suppress() { // explains any gain for one window, for paths whose items can't be read off the event
        suppressedUntil = now() + ttlMillis;
    }

    public synchronized int spend(ItemKey key, int amount) {
        long now = now();
        if (now < suppressedUntil) {
            return 0;
        }

        Deque<Credit> deque = credits.get(key);
        if (deque == null) {
            return amount;
        }

        int outstanding = amount;
        for (Iterator<Credit> it = deque.iterator(); it.hasNext() && outstanding > 0; ) {
            Credit credit = it.next();
            if (credit.hasExpired(now, ttlMillis)) {
                it.remove();
                continue;
            }
            int taken = Math.min(credit.remaining, outstanding);
            credit.remaining -= taken;
            outstanding -= taken;
            if (credit.remaining == 0) {
                it.remove();
            }
        }

        if (deque.isEmpty()) {
            credits.remove(key);
        }
        return outstanding;
    }

    public synchronized void prune() {
        long now = now();
        credits.values().removeIf(deque -> {
            deque.removeIf(credit -> credit.hasExpired(now, ttlMillis));
            return deque.isEmpty();
        });
    }

    public synchronized void clear() {
        credits.clear();
        suppressedUntil = Long.MIN_VALUE;
    }

    private static long now() {
        return System.nanoTime() / 1_000_000L;
    }

    private static final class Credit {
        private final long depositedAt;
        private int remaining;

        private Credit(int amount, long depositedAt) {
            this.remaining = amount;
            this.depositedAt = depositedAt;
        }

        private boolean hasExpired(long now, long ttlMillis) {
            return now - depositedAt > ttlMillis;
        }
    }
}
