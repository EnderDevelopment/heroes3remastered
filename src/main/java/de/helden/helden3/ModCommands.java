package de.helden.helden3;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.server.permissions.PermissionLevel;

import java.util.Arrays;

/** The /hero command: choose, info, list, ability and reload-free admin clearing. */
public final class ModCommands {
    private ModCommands() {
    }

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                Commands.literal("hero")
                        .then(Commands.literal("choose")
                                .then(Commands.argument("class", StringArgumentType.word())
                                        .suggests((context, builder) -> {
                                            for (HeroClass heroClass : HeroClass.values()) {
                                                if (heroClass != HeroClass.NONE) {
                                                    builder.suggest(heroClass.name().toLowerCase());
                                                }
                                            }
                                            return builder.buildFuture();
                                        })
                                        .executes(ModCommands::chooseHero)))
                        .then(Commands.literal("info").executes(ModCommands::heroInfo))
                        .then(Commands.literal("list").executes(ModCommands::heroList))
                        .then(Commands.literal("ability").executes(ModCommands::useAbility))
                        .then(Commands.literal("clear").executes(ModCommands::clearHero)
                                .then(Commands.argument("player", net.minecraft.commands.arguments.EntityArgument.player())
                                        .requires(source -> source.permissions() instanceof net.minecraft.server.permissions.LevelBasedPermissionSet perms
                                        && perms.level().isEqualOrHigherThan(PermissionLevel.MODERATORS))
                                        .executes(ModCommands::clearHeroOther)))));
    }

    private static int chooseHero(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String input = StringArgumentType.getString(context, "class").toUpperCase();
        HeroClass heroClass;
        try {
            heroClass = HeroClass.valueOf(input);
        } catch (IllegalArgumentException e) {
            context.getSource().sendFailure(Component.literal("Unknown hero class '" + input
                    + "'. Use /hero list to see all classes."));
            return 0;
        }
        if (heroClass == HeroClass.NONE) {
            context.getSource().sendFailure(Component.literal("You cannot choose 'None'."));
            return 0;
        }
        HeldenMod.heroManager().setHeroClass(player.getUUID(), heroClass);
        context.getSource().sendSuccess(() -> Component.literal("You are now a " + heroClass.displayName()
                + "! " + heroClass.description()), false);
        context.getSource().sendSuccess(() -> heroClass.abilityDescription(), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int heroInfo(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        context.getSource().sendSuccess(() -> HeldenMod.heroManager().statusMessage(player.getUUID(),
                context.getSource().getServer().overworld().getGameTime()), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int heroList(CommandContext<CommandSourceStack> context) {
        for (HeroClass heroClass : HeroClass.values()) {
            if (heroClass == HeroClass.NONE) {
                continue;
            }
            context.getSource().sendSuccess(() -> Component.literal(heroClass.displayName() + ": "
                    + heroClass.description() + " | " + heroClass.abilityDescription().getString()), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int useAbility(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        HeroClass heroClass = HeldenMod.heroManager().getHeroClass(player.getUUID());
        if (heroClass == HeroClass.NONE) {
            context.getSource().sendFailure(Component.literal("Choose a hero class first: /hero choose <class>"));
            return 0;
        }
        HeroAbility ability = heroClass.ability();
        int remaining = HeldenMod.heroManager().remainingCooldown(player.getUUID(),
                context.getSource().getServer().overworld().getGameTime());
        if (remaining > 0) {
            context.getSource().sendFailure(Component.literal(ability.abilityName() + " is on cooldown for another "
                    + remaining + " seconds."));
            return 0;
        }
        long tick = context.getSource().getServer().overworld().getGameTime();
        Component message = ability.execute(player, context.getSource().getLevel());
        HeldenMod.heroManager().startCooldown(player.getUUID(), ability, tick);
        context.getSource().sendSuccess(() -> message, false);
        return Command.SINGLE_SUCCESS;
    }

    private static int clearHero(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        HeldenMod.heroManager().setHeroClass(player.getUUID(), HeroClass.NONE);
        context.getSource().sendSuccess(() -> Component.literal("Your hero class has been removed."), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int clearHeroOther(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer target = net.minecraft.commands.arguments.EntityArgument.getPlayer(context, "player");
        HeldenMod.heroManager().setHeroClass(target.getUUID(), HeroClass.NONE);
        context.getSource().sendSuccess(() -> Component.literal("Removed the hero class of "
                + target.getName().getString() + "."), true);
        target.sendSystemMessage(Component.literal("Your hero class has been removed by an admin."));
        return Command.SINGLE_SUCCESS;
    }

    public static String classNames() {
        return Arrays.toString(Arrays.stream(HeroClass.values())
                .filter(c -> c != HeroClass.NONE).map(Enum::name).toArray());
    }
}
