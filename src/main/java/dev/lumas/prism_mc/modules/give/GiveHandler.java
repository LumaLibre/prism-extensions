package dev.lumas.prism_mc.modules.give;

@FunctionalInterface
public interface GiveHandler {

    void onProgrammaticGive(GiveDetection detection);
}
