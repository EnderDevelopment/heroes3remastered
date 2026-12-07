package de.helden.helden3;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

import java.util.List;

/** The hero classes a player can choose. */
public enum HeroClass {
    NONE("None", "You are not a hero yet. Use /hero choose <class>.", List.of()),
    WARRIOR("Warrior", "Strength, resistance and regeneration: a front-line fighter.",
            List.of(new HeroEffect(MobEffects.STRENGTH, 1, 240),
                    new HeroEffect(MobEffects.RESISTANCE, 0, 240),
                    new HeroEffect(MobEffects.REGENERATION, 0, 120))),
    MAGE("Mage", "Speed, night vision and fire resistance: a mobile spell caster.",
            List.of(new HeroEffect(MobEffects.SPEED, 1, 240),
                    new HeroEffect(MobEffects.FIRE_RESISTANCE, 0, 240),
                    new HeroEffect(MobEffects.NIGHT_VISION, 0, 240))),
    ARCHER("Archer", "Jump boost, speed and slow falling: an agile marksman.",
            List.of(new HeroEffect(MobEffects.JUMP_BOOST, 1, 240),
                    new HeroEffect(MobEffects.SPEED, 0, 240),
                    new HeroEffect(MobEffects.SLOW_FALLING, 0, 120))),
    HEALER("Healer", "Regeneration, absorption and water breathing: the support hero.",
            List.of(new HeroEffect(MobEffects.REGENERATION, 1, 120),
                    new HeroEffect(MobEffects.ABSORPTION, 1, 240),
                    new HeroEffect(MobEffects.WATER_BREATHING, 0, 240))),
    ASSASSIN("Assassin", "Speed, glowing enemies and night vision: strike from the dark.",
            List.of(new HeroEffect(MobEffects.SPEED, 2, 240),
                    new HeroEffect(MobEffects.NIGHT_VISION, 0, 240),
                    new HeroEffect(MobEffects.JUMP_BOOST, 0, 240)));

    private final String displayName;
    private final String description;
    private final List<HeroEffect> passives;

    HeroClass(String displayName, String description, List<HeroEffect> passives) {
        this.displayName = displayName;
        this.description = description;
        this.passives = passives;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }

    public List<HeroEffect> passives() {
        return passives;
    }

    public Component abilityDescription() {
        return Component.literal("Active ability: " + ability().abilityName()
                + " (cooldown " + ability().cooldownSeconds() + "s): " + ability().description());
    }

    public HeroAbility ability() {
        return switch (this) {
            case NONE -> HeroAbility.NONE;
            case WARRIOR -> HeroAbility.WAR_CRY;
            case MAGE -> HeroAbility.FROST_NOVA;
            case ARCHER -> HeroAbility.BATTLE_DASH;
            case HEALER -> HeroAbility.HEALING_LIGHT;
            case ASSASSIN -> HeroAbility.SHADOW_STEP;
        };
    }

    /** A passive effect with amplifier and duration in ticks. */
    public record HeroEffect(Holder<MobEffect> effect, int amplifier, int durationTicks) {
    }
}
