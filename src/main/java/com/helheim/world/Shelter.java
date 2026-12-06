package com.helheim.world;

import net.minecraft.core.BlockPos;

/**
 * O abrigo de chegada em Helheim. Tudo é derivado de um único ponto gravado em disco:
 * {@code floor}, o bloco de chão livre no centro do salão (o nível dos pés de quem está dentro).
 *
 * <pre>
 *          norte (−Z)
 *   ┌──────────────────┐
 *   │ barril   [PIRA]  │  pira em (0, 0, −2)
 *   │   ·   ·  │  ·    │  fileira central: linha de pórfiro
 *   │ [chegada]        │  chegada em (0, 0, +1), olhando para a pira
 *   │   ·   ·  │  ·    │
 *   └───────╫──────────┘  porta em (0, 0, +4)
 *        [varanda]
 *          sul (+Z)
 * </pre>
 */
public record Shelter(BlockPos floor) {
    /** Posição do centro do abrigo no plano horizontal: fica inteiro dentro do chunk (0, 0). */
    public static final int CENTER_X = 8;
    public static final int CENTER_Z = 8;
    /** Alcance da construção a partir do centro: 5 blocos para cada lado (11 × 11). */
    public static final int HALF = 5;

    public static final int ARRIVAL_DZ = 1;
    public static final int BRAZIER_DZ = -2;
    public static final int DOOR_DZ = 4;

    /** Rumo ao chegar: de frente para a Pira de Retorno (norte). */
    public static final float ARRIVAL_YAW = 180.0F;

    public Shelter {
        floor = floor.immutable();
    }

    /** Onde o viajante deve surgir, de frente para a pira. */
    public BlockPos arrival() {
        return floor.offset(0, 0, ARRIVAL_DZ);
    }

    public BlockPos brazier() {
        return floor.offset(0, 0, BRAZIER_DZ);
    }

    public BlockPos door() {
        return floor.offset(0, 0, DOOR_DZ);
    }
}
