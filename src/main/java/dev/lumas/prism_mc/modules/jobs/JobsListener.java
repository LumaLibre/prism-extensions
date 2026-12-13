package dev.lumas.prism_mc.modules.jobs;

import com.gamingmesh.jobs.api.JobsJoinEvent;
import com.gamingmesh.jobs.api.JobsLeaveEvent;
import com.gamingmesh.jobs.api.JobsLevelUpEvent;
import com.gamingmesh.jobs.api.JobsPaymentEvent;
import com.gamingmesh.jobs.api.JobsPrePaymentEvent;
import com.gamingmesh.jobs.container.CurrencyType;
import com.gamingmesh.jobs.container.Job;
import com.gamingmesh.jobs.container.JobsPlayer;
import com.gamingmesh.jobs.container.Title;
import dev.lumas.prism_mc.prism.PrismService;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.prism_mc.prism.api.actions.Action;
import org.prism_mc.prism.api.actions.metadata.Metadata;
import org.prism_mc.prism.api.actions.types.ActionType;
import org.prism_mc.prism.paper.api.activities.PaperActivity;

final class JobsListener implements Listener {

    private static final String PAYMENT_ACTION = "jobs-payment";
    private static final String LEVEL_UP_ACTION = "jobs-levelup";
    private static final String JOIN_ACTION = "jobs-join";
    private static final String LEAVE_ACTION = "jobs-leave";

    private final PrismService prism;
    private final JobEarnings earnings;
    private final ActionType paymentAction;
    private final ActionType levelUpAction;
    private final ActionType joinAction;
    private final ActionType leaveAction;

    JobsListener(PrismService prism, JobEarnings earnings) {
        this.prism = prism;
        this.earnings = earnings;
        this.paymentAction = prism.genericAction(PAYMENT_ACTION, "earned");
        this.levelUpAction = prism.genericAction(LEVEL_UP_ACTION, "leveled up");
        this.joinAction = prism.genericAction(JOIN_ACTION, "joined");
        this.leaveAction = prism.genericAction(LEAVE_ACTION, "left");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJobsPrePayment(JobsPrePaymentEvent event) {
        OfflinePlayer player = event.getPlayer();
        if (player == null) {
            return;
        }

        earnings.add(
            player.getUniqueId(),
            JobSource.of(player.getUniqueId(), event.getJob(), event.getActionInfo()),
            event.getAmount(),
            event.getPoints(),
            event.getExp()
        );
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJobsPayment(JobsPaymentEvent event) {
        OfflinePlayer offline = event.getPlayer();
        if (offline == null) {
            return;
        }

        Map<JobSource, JobEarnings.Share> bySource = earnings.drain(offline.getUniqueId(), event.getPayment());
        if (!(offline instanceof Player player) || !player.isOnline()) {
            return;
        }

        for (Map.Entry<JobSource, JobEarnings.Share> entry : bySource.entrySet()) {
            JobEarnings.Share share = entry.getValue();
            String amounts = describePayment(share.amounts());
            if (amounts == null) {
                continue;
            }

            String source = entry.getKey() == null ? "unattributed" : entry.getKey().describe(share.count());
            record(paymentAction, player, source + ": " + amounts, null);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJobsLevelUp(JobsLevelUpEvent event) {
        Player player = online(event.getPlayer());
        if (player == null) {
            return;
        }

        String descriptor = jobName(event.getJob()) + " to level " + event.getLevel();

        Metadata metadata = null;
        String oldTitle = titleName(event.getOldTitle());
        String newTitle = titleName(event.getNewTitle());
        if (newTitle != null && !newTitle.equals(oldTitle)) {
            metadata = Metadata.builder().newName(newTitle).build();
        }

        record(levelUpAction, player, descriptor, metadata);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJobsJoin(JobsJoinEvent event) {
        Player player = online(event.getPlayer());
        if (player == null) {
            return;
        }

        record(joinAction, player, jobName(event.getJob()), null);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJobsLeave(JobsLeaveEvent event) {
        Player player = online(event.getPlayer());
        if (player == null) {
            return;
        }

        record(leaveAction, player, jobName(event.getJob()), null);
    }

    private void record(ActionType type, Player player, String descriptor, Metadata metadata) {
        Action action = metadata == null
            ? prism.actionFactory().createGenericAction(type, descriptor)
            : prism.actionFactory().createGenericAction(type, descriptor, metadata);

        prism.record(PaperActivity.builder()
            .action(action)
            .location(player.getLocation())
            .cause(player)
            .build());
    }

    // prism needs a location and a player cause, so offline targets (e.g. admin commands) are skipped
    private static Player online(JobsPlayer jobsPlayer) {
        if (jobsPlayer == null) {
            return null;
        }
        Player player = jobsPlayer.getPlayer();
        return player != null && player.isOnline() ? player : null;
    }

    private static String jobName(Job job) {
        return job != null && job.getName() != null ? job.getName() : "unknown job";
    }

    private static String titleName(Title title) {
        return title == null ? null : title.getName();
    }

    private static String describePayment(Map<CurrencyType, Double> payment) {
        if (payment == null || payment.isEmpty()) {
            return null;
        }

        StringJoiner joiner = new StringJoiner(", ");
        for (CurrencyType type : CurrencyType.values()) {
            Double amount = payment.get(type);
            if (amount == null || amount == 0D || amount.isNaN()) {
                continue;
            }
            joiner.add(String.format(Locale.ROOT, "%.2f %s", amount, type.getName().toLowerCase(Locale.ROOT)));
        }

        return joiner.length() == 0 ? null : joiner.toString();
    }
}
