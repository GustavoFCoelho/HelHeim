package com.helheim.registry;

import com.helheim.Helheim;
import com.helheim.block.ReturnBrazierBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Helheim.MOD_ID);

    /**
     * Pira de Retorno: a fogueira fria do abrigo em Helheim. Acionada com a mão vazia, leva o
     * jogador de volta à fogueira das almas de onde partiu.
     *
     * <p>É inquebrável em Sobrevivência (como a bedrock) e não pode ser apagada, empurrada por
     * pistão nem despejada com balde: o retorno nunca pode ser destruído, evitando que alguém
     * prenda os outros no reino dos mortos. Em Criativo pode ser removida normalmente.</p>
     */
    public static final DeferredHolder<Block, ReturnBrazierBlock> RETURN_BRAZIER = BLOCKS.registerBlock(
            "return_brazier",
            ReturnBrazierBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(-1.0F, 3600000.0F)
                    .sound(SoundType.WOOD)
                    .lightLevel(state -> 10)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)
    );

    private ModBlocks() {
    }
}
