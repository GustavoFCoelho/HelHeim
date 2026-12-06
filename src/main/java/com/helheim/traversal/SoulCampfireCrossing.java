package com.helheim.traversal;

import com.helheim.world.HelheimLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * A abertura da travessia: usar (botão direito) uma <b>pérola do End</b> em uma
 * <b>fogueira das almas acesa</b>, fora de Helheim.
 *
 * <p>Fora desse caso a pérola se comporta exatamente como no Minecraft: o evento não é
 * tocado e o arremesso normal continua acontecendo. Agachado, o uso também é preservado
 * (serve para apoiar blocos na fogueira).</p>
 *
 * <p>O clique apenas agenda a travessia para o tick seguinte; a pérola só é gasta quando a
 * travessia acontece de fato, e um clique repetido enquanto ela está pendente é ignorado.</p>
 */
public final class SoulCampfireCrossing {
    private SoulCampfireCrossing() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() == null || !event.getItemStack().is(Items.ENDER_PEARL)) {
            return;
        }
        if (event.getEntity().isShiftKeyDown() || event.getEntity().isSpectator()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        if (!state.is(Blocks.SOUL_CAMPFIRE) || !state.getValue(BlockStateProperties.LIT)) {
            return;
        }
        if (HelheimLevel.isHelheim(event.getLevel())) {
            return;
        }

        // O uso fica consumido com sucesso nos dois lados: animação de uso, sem arremesso da pérola.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (CrossTravel.scheduleCrossing(player, event.getHand(), pos)) {
            player.displayClientMessage(Component.translatable("message.helheim.crossing"), true);
        }
    }
}
