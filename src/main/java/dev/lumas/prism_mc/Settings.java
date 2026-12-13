package dev.lumas.prism_mc;

public final class Settings {

    private Settings() {}

    public static final boolean TELEPORT_LOGGING = true;
    public static final boolean GIVE_DETECTION = false;
    public static final boolean ITEM_LIFECYCLE = true;
    public static final boolean TRASH_LOGGING = true;
    public static final boolean JOBS_LOGGING = true;
    public static final boolean QUICKSHOP_LOGGING = true;

    public static final class Give {

        private Give() {}

        public static final int INTERVAL_TICKS = 4;

        private static final int CREDIT_TTL_TICKS = INTERVAL_TICKS + 1;

        public static final long CREDIT_TTL_MILLIS = CREDIT_TTL_TICKS * 50L;

        public static final boolean IGNORE_CREATIVE = true; // design
        public static final boolean LOG_TO_CONSOLE = false;
    }

    public static final class Items {

        private Items() {}

        public static final boolean DESPAWN = true;
        public static final boolean DESTROY = true;

        // prism already logs both actions for airtagged items, so without this they get two rows
        public static final boolean SKIP_AIRTAGGED = true;
    }

    public static final class Trash {

        private Trash() {}

        public static final boolean ESSENTIALS = true;
        public static final boolean NEXO = true;
    }
}
