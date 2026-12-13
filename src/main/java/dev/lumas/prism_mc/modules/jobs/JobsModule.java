package dev.lumas.prism_mc.modules.jobs;

import dev.lumas.prism_mc.core.ExtensionModule;

public final class JobsModule extends ExtensionModule {

    public static final String PLUGIN_NAME = "Jobs";

    private final JobEarnings earnings = new JobEarnings();

    public JobsModule() {
        super("jobs-logging");
    }

    @Override
    protected void onEnable() {
        register(new JobsListener(context().prism(), earnings));
    }

    @Override
    protected void onDisable() {
        earnings.clear();
    }
}
