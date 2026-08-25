package dev.lumas.prism_mc.modules.give;

import dev.lumas.prism_mc.Settings;
import dev.lumas.prism_mc.core.ExtensionModule;
import dev.lumas.prism_mc.modules.give.listener.InventoryAcquisitionListener;
import dev.lumas.prism_mc.modules.give.listener.PlayerAcquisitionListener;
import dev.lumas.prism_mc.modules.give.listener.PlayerLifecycleListener;
import dev.lumas.prism_mc.modules.give.sink.LoggingGiveRecorder;
import dev.lumas.prism_mc.modules.give.sink.PrismGiveRecorder;
import org.bukkit.entity.Player;

public final class GiveDetectionModule extends ExtensionModule {

    private GiveDetector detector;

    public GiveDetectionModule() {
        super("give-detection");
    }

    @Override
    protected void onEnable() {
        GiveHandler handler = Settings.Give.LOG_TO_CONSOLE
            ? new LoggingGiveRecorder(context().logger())
            : new PrismGiveRecorder(context().prism());

        detector = new GiveDetector(context().plugin(), handler);

        register(new InventoryAcquisitionListener(detector));
        register(new PlayerAcquisitionListener(detector));
        register(new PlayerLifecycleListener(detector));

        for (Player player : context().plugin().getServer().getOnlinePlayers()) {
            detector.refresh(player, player.getGameMode());
        }
    }

    @Override
    protected void onDisable() {
        if (detector != null) {
            detector.shutdown();
            detector = null;
        }
    }
}
