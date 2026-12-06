package com.helheim.world;

import com.helheim.Helheim;
import com.helheim.block.ReturnBrazierBlock;
import com.helheim.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Garante que existe um abrigo para receber os viajantes.
 *
 * <p>Hoje todas as fogueiras levam ao mesmo abrigo, o Limiar de Helheim (a chave {@link #THRESHOLD_KEY}
 * fica gravada para que abrigos adicionais possam ser registrados depois sem mudar o formato).
 * O abrigo é construído uma única vez e registrado em {@link ShelterData}; entradas seguintes
 * apenas o reutilizam, sem tocar em nenhum bloco colocado por jogadores.</p>
 */
public final class ShelterManager {
    public static final long THRESHOLD_KEY = 0L;

    private ShelterManager() {
    }

    /** Devolve o abrigo do Limiar, construindo-o apenas se ainda não existir. */
    public static Shelter ensureShelter(ServerLevel helheim) {
        ShelterData data = ShelterData.get(helheim);
        Shelter shelter = data.get(THRESHOLD_KEY);
        if (shelter == null) {
            shelter = ShelterStructure.build(helheim);
            data.put(THRESHOLD_KEY, shelter);
            Helheim.LOGGER.info("Abrigo do Limiar construído em {}", shelter.floor());
            return shelter;
        }

        // Rede de segurança: a pira não pode ser quebrada em Sobrevivência, mas um operador em
        // Criativo ou um comando poderia removê-la. Nesse caso ela volta apenas se o lugar
        // estiver vazio; se um jogador construiu ali, a obra dele é respeitada.
        BlockPos brazierPos = shelter.brazier();
        BlockState current = helheim.getBlockState(brazierPos);
        if (!current.is(ModBlocks.RETURN_BRAZIER.get()) && current.canBeReplaced()) {
            helheim.setBlock(brazierPos, ModBlocks.RETURN_BRAZIER.get().defaultBlockState()
                    .setValue(ReturnBrazierBlock.FACING, Direction.SOUTH), 3);
            Helheim.LOGGER.warn("A Pira de Retorno havia sumido de {} e foi recolocada", brazierPos);
        }
        return shelter;
    }
}
