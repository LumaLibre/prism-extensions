package dev.lumas.prism_mc.modules.jobs;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.ActionInfo;
import com.gamingmesh.jobs.container.Job;
import com.gamingmesh.jobs.container.JobProgression;
import com.gamingmesh.jobs.container.JobsPlayer;
import java.util.Locale;
import java.util.UUID;

// The job, the player's level in it, and jobs action a payment came from
record JobSource(String job, Integer level, String action, String target) {

    static JobSource of(UUID player, Job job, ActionInfo info) {
        String jobName = job != null && job.getName() != null ? job.getName() : "unknown job";
        Integer level = levelOf(player, job);
        if (info == null || info.getType() == null) {
            return new JobSource(jobName, level, null, null);
        }

        String target = info.getNameWithSub();
        if (target == null || target.isBlank()) {
            target = info.getName();
        } else if (target.endsWith(":0")) {
            target = target.substring(0, target.length() - 2);
        }

        return new JobSource(
            jobName,
            level,
            info.getType().name().toLowerCase(Locale.ROOT),
            target == null || target.isBlank() ? null : target.toLowerCase(Locale.ROOT)
        );
    }

    // e.g. "Blacksmith lvl 12 (smelt gold_ingot x3)"
    String describe(int count) {
        StringBuilder builder = new StringBuilder(job);
        if (level != null) {
            builder.append(" lvl ").append(level);
        }
        if (action == null) {
            return builder.toString();
        }

        builder.append(" (").append(action);
        if (target != null) {
            builder.append(' ').append(target);
        }
        if (count > 1) {
            builder.append(" x").append(count);
        }
        return builder.append(')').toString();
    }

    private static Integer levelOf(UUID player, Job job) {
        if (job == null) {
            return null;
        }
        JobsPlayer jobsPlayer = Jobs.getPlayerManager().getJobsPlayer(player);
        if (jobsPlayer == null) {
            return null;
        }
        JobProgression progression = jobsPlayer.getJobProgression(job);
        return progression == null ? null : progression.getLevel();
    }
}
