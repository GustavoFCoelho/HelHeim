package com.helheim.command;

import com.helheim.registry.ModAttachments;
import com.helheim.traversal.ReturnAnchor;
import com.helheim.world.HelheimLevel;
import com.helheim.world.Shelter;
import com.helheim.world.ShelterData;
import com.helheim.world.ShelterManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.bus.api.SubscribeEvent;

/**
 * {@code /helheim info [jogador]} — diagnóstico somente leitura, para operadores (nível 2).
 * Mostra onde o jogador está, qual é o vínculo de retorno gravado para ele e a situação do
 * abrigo. Existe para que a revisão confira a persistência sem depender de interface gráfica.
 */
public final class HelheimCommands {
    private HelheimCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("helheim")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("info")
                                .executes(ctx -> report(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(ctx -> report(ctx.getSource(), EntityArgument.getPlayer(ctx, "target"))))));
    }

    private static int report(CommandSourceStack source, ServerPlayer target) {
        source.sendSuccess(() -> Component.translatable("command.helheim.info.player",
                target.getDisplayName().getString(),
                target.level().dimension().location().toString(),
                target.getX(), target.getY(), target.getZ(),
                gameTypeName(target.gameMode.getGameModeForPlayer())), false);

        ReturnAnchor anchor = target.getData(ModAttachments.RETURN_ANCHOR).orElse(null);
        if (anchor == null) {
            source.sendSuccess(() -> Component.translatable("command.helheim.info.no_anchor"), false);
        } else {
            source.sendSuccess(() -> Component.translatable("command.helheim.info.anchor",
                    anchor.dimension().location().toString(),
                    anchor.campfire().getX(), anchor.campfire().getY(), anchor.campfire().getZ()), false);
        }

        ServerLevel helheim = HelheimLevel.get(target.level().getServer());
        if (helheim == null) {
            source.sendSuccess(() -> Component.translatable("command.helheim.info.no_dimension"), false);
        } else {
            Shelter shelter = ShelterData.get(helheim).get(ShelterManager.THRESHOLD_KEY);
            if (shelter == null) {
                source.sendSuccess(() -> Component.translatable("command.helheim.info.shelter_none"), false);
            } else {
                source.sendSuccess(() -> Component.translatable("command.helheim.info.shelter",
                        pos(shelter.floor()), pos(shelter.brazier()), pos(shelter.arrival())), false);
            }
        }
        return 1;
    }

    private static String pos(net.minecraft.core.BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    private static String gameTypeName(GameType type) {
        return switch (type) {
            case SURVIVAL -> "survival";
            case CREATIVE -> "creative";
            case ADVENTURE -> "adventure";
            case SPECTATOR -> "spectator";
        };
    }
}
