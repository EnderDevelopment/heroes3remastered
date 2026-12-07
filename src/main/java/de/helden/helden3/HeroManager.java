package de.helden.helden3;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Holds each player's hero class, ability cooldowns and passive effect timers.
 * The state is saved as helden3.nbt inside the world's data folder.
 */
public final class HeroManager {
    private static final LevelResource SAVE_FILE = new LevelResource("data/helden3.nbt");
    private static final long PASSIVE_INTERVAL_TICKS = 20L * 30; // refresh passives every 30 seconds

    private final Map<UUID, PlayerHero> heroes = new HashMap<>();
    private long lastPassiveTick = 0L;

    public static final class PlayerHero {
        public HeroClass heroClass = HeroClass.NONE;
        public long cooldownEndTick = 0L;
    }

    public HeroClass getHeroClass(UUID playerId) {
        return heroes.computeIfAbsent(playerId, id -> new PlayerHero()).heroClass;
    }

    public void setHeroClass(UUID playerId, HeroClass heroClass) {
        heroes.computeIfAbsent(playerId, id -> new PlayerHero()).heroClass = heroClass;
    }

    /** Returns remaining cooldown in seconds, or 0 if the ability is ready. */
    public int remainingCooldown(UUID playerId, long currentTick) {
        PlayerHero hero = heroes.computeIfAbsent(playerId, id -> new PlayerHero());
        long remaining = hero.cooldownEndTick - currentTick;
        return remaining > 0 ? (int) Math.ceil(remaining / 20.0) : 0;
    }

    public void startCooldown(UUID playerId, HeroAbility ability, long currentTick) {
        heroes.computeIfAbsent(playerId, id -> new PlayerHero()).cooldownEndTick =
                currentTick + ability.cooldownSeconds() * 20L;
    }

    /** Applies the passive effects of the player's hero class, called every tick. */
    public void tickPassives(MinecraftServer server, long currentTick) {
        if (currentTick - lastPassiveTick < PASSIVE_INTERVAL_TICKS) {
            return;
        }
        lastPassiveTick = currentTick;
        for (Map.Entry<UUID, PlayerHero> entry : heroes.entrySet()) {
            HeroClass heroClass = entry.getValue().heroClass;
            if (heroClass == HeroClass.NONE) {
                continue;
            }
            var player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                continue;
            }
            for (HeroClass.HeroEffect passive : heroClass.passives()) {
                // Only refresh while the effect is about to end so weaker sources are not overridden.
                var instance = player.getEffect(passive.effect());
                if (instance == null || instance.getDuration() <= 60) {
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(passive.effect(), passive.durationTicks(), passive.amplifier(), true, false));
                }
            }
        }
    }

    /** Saves all hero data to the world folder. */
    public void save(MinecraftServer server) {
        CompoundTag root = new CompoundTag();
        CompoundTag players = new CompoundTag();
        for (Map.Entry<UUID, PlayerHero> entry : heroes.entrySet()) {
            CompoundTag tag = new CompoundTag();
            tag.putString("class", entry.getValue().heroClass.name());
            tag.putLong("cooldown", entry.getValue().cooldownEndTick);
            players.put(entry.getKey().toString(), tag);
        }
        root.put("players", players);
        Path path = server.getWorldPath(SAVE_FILE);
        try {
            Files.createDirectories(path.getParent());
            net.minecraft.nbt.NbtIo.writeCompressed(root, path);
        } catch (IOException e) {
            HeldenMod.LOGGER.error("Failed to save hero data", e);
        }
    }

    /** Loads hero data from the world folder. */
    public void load(MinecraftServer server) {
        Path path = server.getWorldPath(SAVE_FILE);
        if (!Files.exists(path)) {
            return;
        }
        try {
            CompoundTag root = net.minecraft.nbt.NbtIo.readCompressed(path, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            CompoundTag players = root.getCompoundOrEmpty("players");
            for (String key : players.keySet()) {
                CompoundTag tag = players.getCompoundOrEmpty(key);
                PlayerHero hero = heroes.computeIfAbsent(UUID.fromString(key), id -> new PlayerHero());
                hero.heroClass = HeroClass.valueOf(tag.getStringOr("class", "NONE"));
                hero.cooldownEndTick = tag.getLongOr("cooldown", 0L);
            }
        } catch (IOException e) {
            HeldenMod.LOGGER.error("Failed to load hero data", e);
        }
    }

    public Component statusMessage(UUID playerId, long currentTick) {
        HeroClass heroClass = getHeroClass(playerId);
        if (heroClass == HeroClass.NONE) {
            return Component.literal("You have no hero class. Use /hero choose <class> to pick one.");
        }
        int cd = remainingCooldown(playerId, currentTick);
        return Component.literal(heroClass.displayName() + " - ability: " + heroClass.ability().name()
                + (cd > 0 ? " (ready in " + cd + "s)" : " (ready)"));
    }
}
