package com.helheim.block;

import com.helheim.traversal.CrossTravel;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Pira de Retorno — a fogueira fria do abrigo em Helheim.
 *
 * <p><b>Como usar:</b> com a <b>mão principal vazia</b>, clique com o botão direito na pira. O
 * jogador volta para um ponto seguro ao lado da fogueira das almas de onde partiu. Não consome
 * nenhum item, então funciona desde a primeira visita, mesmo com a única pérola já gasta. Um
 * item na mão secundária (um escudo, por exemplo) não atrapalha.</p>
 *
 * <p><b>Com a mão principal ocupada</b>, a pira não faz nada além de avisar que só responde à mão
 * vazia. O clique é consumido: o cliente não chega a tentar a mão secundária, não apoia bloco na
 * pira e não usa o item (não arremessa pérola, não come, não coloca bloco). Isso evita retornos
 * acidentais enquanto o jogador constrói ou manuseia itens perto da pira. <b>Agachado</b>, a pira é
 * ignorada e o uso padrão do item acontece: é assim que se constrói apoiado nela.</p>
 *
 * <p>O visual reaproveita o modelo da fogueira das almas do próprio Minecraft (chama azul
 * animada), sem textura própria nesta etapa. O modelo da pira declara a camada de recorte
 * ({@code render_type: cutout}), senão a chama seria desenhada com fundo opaco.</p>
 */
public class ReturnBrazierBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0);
    private static final Component HAND_NOT_EMPTY =
            Component.translatable("message.helheim.return_brazier.hand_not_empty");

    public ReturnBrazierBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(ReturnBrazierBlock::new);
    }

    /**
     * Só a mão principal decide, e ela decide na primeira tentativa do cliente. Se ele devolvesse
     * "passe" com a mão ocupada, o cliente seguiria para a mão secundária e para o uso do item
     * da mão principal — e a pira dispararia ou o item seria usado sem o jogador querer.
     */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!player.getMainHandItem().isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(HAND_NOT_EMPTY, true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return trigger(level, player, pos);
    }

    /**
     * Sem item na mão, a pira já foi decidida em {@link #useItemOn}. Chegar aqui significa que a
     * tentativa com item passou (por exemplo, agachado): a pira fica de fora para que o uso
     * padrão do item aconteça.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return InteractionResult.PASS;
    }

    private static ItemInteractionResult trigger(Level level, Player player, BlockPos pos) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            player.displayClientMessage(Component.translatable("message.helheim.returning"), true);
            CrossTravel.scheduleReturn(serverPlayer, pos);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Crepitar suave e línguas de fogo frio subindo dos lenhos. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0) {
            level.playLocalSound(
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
                    0.25F + random.nextFloat() * 0.25F,
                    0.75F + random.nextFloat() * 0.5F,
                    false);
        }
        if (random.nextInt(3) == 0) {
            level.addAlwaysVisibleParticle(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6,
                    pos.getY() + 0.5 + random.nextDouble() * 0.35,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6,
                    0.0, 0.004 + random.nextDouble() * 0.006, 0.0);
        }
    }
}
