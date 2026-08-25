package dev.lumas.prism_mc.modules.give.sink;

import dev.lumas.prism_mc.modules.give.GiveDetection;
import dev.lumas.prism_mc.modules.give.GiveHandler;
import java.util.Locale;
import java.util.logging.Logger;

public final class LoggingGiveRecorder implements GiveHandler {

    private final Logger logger;

    public LoggingGiveRecorder(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void onProgrammaticGive(GiveDetection detection) {
        logger.info(String.format(
            "Unexplained inventory gain: %s received %d %s",
            detection.player().getName(),
            detection.amount(),
            detection.item().material().name().toLowerCase(Locale.ROOT)
        ));
    }
}
