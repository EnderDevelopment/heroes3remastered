package de.helden.helden3;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main entrypoint of the Helden 3 hero class mod. */
public class HeldenMod implements ModInitializer {
    public static final String MOD_ID = "helden";
    public static final Logger LOGGER = LoggerFactory.getLogger("Helden3");

    private static HeroManager manager = new HeroManager();

    public static HeroManager heroManager() {
        return manager;
    }

    public static void resetManager() {
        manager = new HeroManager();
    }

    @Override
    public void onInitialize() {
        ModEvents.init();
        ModCommands.init();
        LOGGER.info("Helden 3 initialized. Available hero classes: {}", ModCommands.classNames());
    }
}
