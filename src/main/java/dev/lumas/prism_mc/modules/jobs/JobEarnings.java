package dev.lumas.prism_mc.modules.jobs;

import com.gamingmesh.jobs.container.CurrencyType;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class JobEarnings {

    private static final double EPSILON = 1.0E-9;

    private final Map<UUID, Map<JobSource, Earnings>> pending = new ConcurrentHashMap<>();

    void add(UUID player, JobSource source, double money, double points, double exp) {
        if (money == 0D && points == 0D && exp == 0D) {
            return;
        }

        pending.compute(player, (uuid, sources) -> {
            if (sources == null) {
                sources = new LinkedHashMap<>();
            }
            Earnings earnings = sources.computeIfAbsent(source, key -> new Earnings());
            earnings.count++;
            earnings.amounts.merge(CurrencyType.MONEY, money, Double::sum);
            earnings.amounts.merge(CurrencyType.POINTS, points, Double::sum);
            earnings.amounts.merge(CurrencyType.EXP, exp, Double::sum);
            return sources;
        });
    }

    /**
     * Splits what was actually paid between the job actions that earned it since the last payout, in
     * proportion to what each earned before boosts and taxes. A currency nothing tracked earned is
     * returned under a {@code null} source.
     */
    Map<JobSource, Share> drain(UUID player, Map<CurrencyType, Double> paid) {
        Map<JobSource, Earnings> earned = pending.remove(player);
        Map<JobSource, Share> split = new LinkedHashMap<>();

        for (Map.Entry<CurrencyType, Double> entry : paid.entrySet()) {
            CurrencyType currency = entry.getKey();
            double total = entry.getValue() == null ? 0D : entry.getValue();
            if (total == 0D || Double.isNaN(total)) {
                continue;
            }

            double weight = 0D;
            if (earned != null) {
                for (Earnings earnings : earned.values()) {
                    weight += earnings.amounts.getOrDefault(currency, 0D);
                }
            }

            if (Math.abs(weight) < EPSILON) {
                split.computeIfAbsent(null, key -> new Share(0)).amounts().put(currency, total);
                continue;
            }

            for (Map.Entry<JobSource, Earnings> source : earned.entrySet()) {
                double amount = source.getValue().amounts.getOrDefault(currency, 0D);
                if (amount == 0D) {
                    continue;
                }
                split.computeIfAbsent(source.getKey(), key -> new Share(source.getValue().count))
                    .amounts().put(currency, total * amount / weight);
            }
        }

        return split;
    }

    void clear() {
        pending.clear();
    }

    // What a job action contributed to one payout (and how many times it happened)
    record Share(int count, EnumMap<CurrencyType, Double> amounts) {
        private Share(int count) {
            this(count, new EnumMap<>(CurrencyType.class));
        }
    }

    private static final class Earnings {
        private final EnumMap<CurrencyType, Double> amounts = new EnumMap<>(CurrencyType.class);
        private int count;
    }
}
