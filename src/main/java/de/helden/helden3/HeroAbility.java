package de.helden.helden3;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** The active abilities, one per hero class. Each is bound to the hero who uses it. */
public enum HeroAbility {
    NONE("None", "No active ability.", 0),
    WAR_CRY("War Cry", "Strength III, Resistance II and Regeneration II for 15 seconds.", 60),
    FROST_NOVA("Frost Nova", "Freezes all enemies within 6 blocks: slowness and weakness for 10 seconds.", 45),
    BATTLE_DASH("Battle Dash", "Speed III and Jump Boost III for 15 seconds.", 40),
    HEALING_LIGHT("Healing Light", "Full instant health plus absorption IV for 20 seconds.", 50),
    SHADOW_STEP("Shadow Step", "Invisibility for 10 seconds and Speed II for 15 seconds.", 50);

    private final String name;
    private final String description;
    private final int cooldownSeconds;

    HeroAbility(String name, String description, int cooldownSeconds) {
        this.name = name;
        this.description = description;
        this.cooldownSeconds = cooldownSeconds;
    }

    public String abilityName() {
        return name;
    }

    public String description() {
        return description;
    }

    public int cooldownSeconds() {
        return cooldownSeconds;
    }

    /** Executes the ability for the given hero. Returns a message describing what happened. */
    public Component execute(ServerPlayer player, ServerLevel level) {
        switch (this) {
            case WAR_CRY -> {
                player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 300, 2));
                player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 300, 1));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 1));
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 30, 0.5, 0.5, 0.5, 0.1);
                level.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.0f, 1.2f);
                return Component.literal("War Cry! You feel unstoppable.");
            }
            case FROST_NOVA -> {
                AABB box = player.getBoundingBox().inflate(6.0);
                List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                        e -> e != player && e.isAlive() && !(e instanceof ServerPlayer));
                int frozen = 0;
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 2));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
                    frozen++;
                }
                level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1, player.getZ(), 60, 3.0, 1.0, 3.0, 0.05);
                level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 0.7f);
                return Component.literal("Frost Nova! " + frozen + " enemies frozen.");
            }
            case BATTLE_DASH -> {
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 300, 2));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 300, 2));
                level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(), 20, 0.5, 0.2, 0.5, 0.1);
                level.playSound(null, player.blockPosition(), SoundEvents.BREEZE_SHOOT, SoundSource.PLAYERS, 1.0f, 1.0f);
                return Component.literal("Battle Dash! Move like the wind.");
            }
            case HEALING_LIGHT -> {
                player.heal(player.getMaxHealth());
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 3));
                level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.5, player.getZ(), 15, 0.5, 0.5, 0.5, 0.0);
                level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.5f);
                return Component.literal("Healing Light! You are fully healed.");
            }
            case SHADOW_STEP -> {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200, 0));
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 300, 1));
                level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1, player.getZ(), 40, 0.5, 1.0, 0.5, 0.05);
                level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.8f);
                return Component.literal("Shadow Step! You melt into the darkness.");
            }
            case NONE -> {
            }
        }
        return Component.literal("This hero class has no active ability.");
    }
}
