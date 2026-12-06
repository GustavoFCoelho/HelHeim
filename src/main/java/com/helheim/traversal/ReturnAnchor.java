package com.helheim.traversal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * A fogueira das almas de origem de um jogador: em qual dimensão e em que bloco ela estava
 * quando a travessia começou.
 *
 * <p>O ponto seguro de retorno {@code não} é gravado: ele é recalculado na hora de voltar,
 * para que o jogador nunca seja depositado dentro de um bloco que alguém colocou depois.</p>
 */
public record ReturnAnchor(ResourceKey<Level> dimension, BlockPos campfire) {
    public static final Codec<ReturnAnchor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(ReturnAnchor::dimension),
            BlockPos.CODEC.fieldOf("campfire").forGetter(ReturnAnchor::campfire)
    ).apply(instance, ReturnAnchor::new));

    public ReturnAnchor {
        campfire = campfire.immutable();
    }
}
