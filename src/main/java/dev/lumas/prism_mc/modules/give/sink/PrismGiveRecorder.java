package dev.lumas.prism_mc.modules.give.sink;

import dev.lumas.prism_mc.modules.give.GiveDetection;
import dev.lumas.prism_mc.modules.give.GiveHandler;
import dev.lumas.prism_mc.prism.PrismService;
import org.prism_mc.prism.api.actions.Action;
import org.prism_mc.prism.api.actions.types.ActionResultType;
import org.prism_mc.prism.api.actions.types.ActionType;
import org.prism_mc.prism.paper.api.activities.PaperActivity;

public final class PrismGiveRecorder implements GiveHandler {

    private static final String ACTION_KEY = "item-give";
    private static final String PAST_TENSE = "received";
    private static final ActionResultType RESULT_TYPE = ActionResultType.CREATES;
    private static final boolean REVERSIBLE = false;

    private final PrismService prism;
    private final ActionType actionType;

    public PrismGiveRecorder(PrismService prism) {
        this.prism = prism;
        this.actionType = prism.itemAction(ACTION_KEY, RESULT_TYPE, REVERSIBLE, PAST_TENSE);
    }

    @Override
    public void onProgrammaticGive(GiveDetection detection) {
        Action action = prism.itemAction(actionType, detection.item().prototype(), detection.amount(), null);

        prism.record(PaperActivity.builder()
            .action(action)
            .location(detection.player().getLocation())
            .cause(detection.player())
            .build());
    }
}
