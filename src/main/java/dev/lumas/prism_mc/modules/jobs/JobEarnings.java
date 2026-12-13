package dev.lumas.prism_mc.modules.jobs;

import com.gamingmesh.jobs.container.CurrencyType;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class JobEarnings {

    private static final double EPSILON = 1.0E-9;

    private final Map<UUID, Map<String, EnumMap<CurrencyType, Double>>> pending = new ConcurrentHashMap<>();

    void add(UUID player, String job, double money, double points, double exp) {
        if (money == 0D && points == 0D && exp == 0D) {
            return;
        }

        pending.compute(player, (uuid, jobs) -> {
            if (jobs == null) {
                jobs = new LinkedHashMap<>();
            }
            EnumMap<CurrencyType, Double> amounts = jobs.computeIfAbsent(job, name -> new EnumMap<>(CurrencyType.class));
            amounts.merge(CurrencyType.MONEY, money, Double::sum);
            amounts.merge(CurrencyType.POINTS, points, Double::sum);
            amounts.merge(CurrencyType.EXP, exp, Double::sum);
            return jobs;
        });
    }

    /**
     * Splits what was actually paid between the jobs that earned it since the last payout, in
     * proportion to what each job earned before boosts and taxes. A currency no tracked job earned is
     * returned under a {@code null} job.
     */
    Map<String, EnumMap<CurrencyType, Double>> drain(UUID player, Map<CurrencyType, Double> paid) {
        Map<String, EnumMap<CurrencyType, Double>> earned = pending.remove(player);
        Map<String, EnumMap<CurrencyType, Double>> split = new LinkedHashMap<>();

        for (Map.Entry<CurrencyType, Double> entry : paid.entrySet()) {
            CurrencyType currency = entry.getKey();
            double total = entry.getValue() == null ? 0D : entry.getValue();
            if (total == 0D || Double.isNaN(total)) {
                continue;
            }

            double weight = 0D;
            if (earned != null) {
                for (EnumMap<CurrencyType, Double> amounts : earned.values()) {
                    weight += amounts.getOrDefault(currency, 0D);
                }
            }

            if (Math.abs(weight) < EPSILON) {
                split.computeIfAbsent(null, job -> new EnumMap<>(CurrencyType.class)).put(currency, total);
                continue;
            }

            for (Map.Entry<String, EnumMap<CurrencyType, Double>> job : earned.entrySet()) {
                double amount = job.getValue().getOrDefault(currency, 0D);
                if (amount == 0D) {
                    continue;
                }
                split.computeIfAbsent(job.getKey(), name -> new EnumMap<>(CurrencyType.class))
                    .put(currency, total * amount / weight);
            }
        }

        return split;
    }

    void clear() {
        pending.clear();
    }
}
