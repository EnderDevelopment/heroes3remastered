package de.helden.helden3;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;

/** Server lifecycle: load/save hero data, tick passives, welcome new heroes. */
public final class ModEvents {
    private ModEvents() {
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> HeldenMod.heroManager().load(server));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> HeldenMod.heroManager().save(server));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> HeldenMod.resetManager());

        ServerTickEvents.END_SERVER_TICK.register(server ->
                HeldenMod.heroManager().tickPassives(server, server.overworld().getGameTime()));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.getPlayer();
            HeroClass heroClass = HeldenMod.heroManager().getHeroClass(player.getUUID());
            if (heroClass == HeroClass.NONE) {
                player.sendSystemMessage(Component.literal(
                        "Welcome! You have no hero class yet. Use /hero list and /hero choose <class>."));
            } else {
                player.sendSystemMessage(Component.literal(
                        "Welcome back, " + heroClass.displayName() + "! Use /hero info for your status."));
            }
        });
    }
}
