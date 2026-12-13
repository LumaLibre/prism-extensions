package dev.lumas.prism_mc.modules.jobs;

import com.gamingmesh.jobs.container.ActionInfo;
import com.gamingmesh.jobs.container.Job;
import java.util.Locale;

// The job and jobs action a payment came from
record JobSource(String job, String action, String target) {

    static JobSource of(Job job, ActionInfo info) {
        String jobName = job != null && job.getName() != null ? job.getName() : "unknown job";
        if (info == null || info.getType() == null) {
            return new JobSource(jobName, null, null);
        }

        String target = info.getNameWithSub();
        if (target == null || target.isBlank()) {
            target = info.getName();
        } else if (target.endsWith(":0")) {
            target = target.substring(0, target.length() - 2);
        }

        return new JobSource(
            jobName,
            info.getType().name().toLowerCase(Locale.ROOT),
            target == null || target.isBlank() ? null : target.toLowerCase(Locale.ROOT)
        );
    }

    // e.g. "Blacksmith (smelt gold_ingot x3)"
    String describe(int count) {
        if (action == null) {
            return job;
        }

        StringBuilder builder = new StringBuilder(job).append(" (").append(action);
        if (target != null) {
            builder.append(' ').append(target);
        }
        if (count > 1) {
            builder.append(" x").append(count);
        }
        return builder.append(')').toString();
    }
}
