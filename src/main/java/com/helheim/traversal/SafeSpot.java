package com.helheim.traversal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Procura, ao redor de um ponto, uma posição onde um jogador pode ser colocado sem risco:
 * chão sólido e plano sob os pés, dois blocos livres para o corpo, sem líquido, sem fogo,
 * sem arbusto que fere e sem outra entidade ocupando o espaço.
 *
 * <p>A busca parte do centro e cresce em ordem de custo: a distância horizontal mais três blocos
 * por cada bloco de afastamento vertical. Assim o retorno cai "junto" e no nível da fogueira,
 * mesmo que alguém tenha construído, obstruído ou esteja parado no lugar. Para baixo ela desce
 * pouco: terreno acidentado, sim; uma caverna sob uma origem entulhada, não. E ninguém surge
 * dentro de outra criatura.</p>
 */
public final class SafeSpot {
    private SafeSpot() {
    }

    private static final Set<Block> UNSAFE_GROUND = Set.of(
            Blocks.MAGMA_BLOCK, Blocks.CACTUS, Blocks.SWEET_BERRY_BUSH, Blocks.WITHER_ROSE,
            Blocks.POINTED_DRIPSTONE, Blocks.POWDER_SNOW);

    /** Nunca desce mais do que isso abaixo do ponto pedido: uma caverna sob uma origem obstruída não é um retorno. */
    private static final int MAX_DESCENT = 2;

    /** Busca com folgas progressivas: raio 2, depois 4, depois 8 blocos. */
    @Nullable
    public static Vec3 find(ServerLevel level, BlockPos center, @Nullable Entity entity) {
        for (int radius : new int[]{2, 4, 8}) {
            Vec3 spot = find(level, center, radius, radius + 2, Math.min(radius, MAX_DESCENT), entity);
            if (spot != null) {
                return spot;
            }
        }
        return null;
    }

    /** Peso de cada bloco de afastamento vertical em relação à distância horizontal, na ordem da busca. */
    private static final double VERTICAL_COST = 3.0;

    /**
     * @param radius alcance horizontal (em blocos) a partir do centro
     * @param up     quantos blocos acima do centro são testados
     * @param down   quantos blocos abaixo do centro são testados
     * @return o centro inferior do bloco seguro, ou {@code null} se nada servir
     */
    @Nullable
    public static Vec3 find(ServerLevel level, BlockPos center, int radius, int up, int down, @Nullable Entity entity) {
        // Cada bloco de altura conta como VERTICAL_COST blocos de distância: um vizinho no nível
        // pedido vençe um ponto longe ou acima. Sem isso, com o ponto central ocupado, a busca subiria
        // até o telhado do abrigo antes de olhar o lado.
        List<Candidate> candidates = new ArrayList<>();
        int maxStep = 2 * Math.max(up, down);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int step = 0; step <= maxStep; step++) {
                    int dy = verticalOffset(step);
                    if (dy <= up && dy >= -down) {
                        candidates.add(new Candidate(dx, dy, dz, Math.sqrt(dx * (double) dx + dz * (double) dz) + VERTICAL_COST * Math.abs(dy)));
                    }
                }
            }
        }
        candidates.sort(Comparator.comparingDouble((Candidate candidate) -> candidate.cost)
                .thenComparing(candidate -> -candidate.dy)
                .thenComparingInt(candidate -> Math.abs(candidate.dx))
                .thenComparingInt(candidate -> candidate.dx)
                .thenComparingInt(candidate -> candidate.dz));

        for (Candidate candidate : candidates) {
            BlockPos feet = center.offset(candidate.dx, candidate.dy, candidate.dz);
            if (isSafe(level, feet, entity) && reachableByDropping(level, center, feet)) {
                return Vec3.atBottomCenterOf(feet);
            }
        }
        return null;
    }

    private record Candidate(int dx, int dy, int dz, double cost) {
    }

    /**
     * Um ponto abaixo do nível pedido só serve se der para chegar até ele descendo: a coluna acima
     * dele, até esse nível, precisa estar livre. Terreno em declive e uma fogueira elevada sobre um
     * piso passam; uma bolsa de ar fechada sob uma origem entulhada, não.
     */
    private static boolean reachableByDropping(ServerLevel level, BlockPos reference, BlockPos feet) {
        for (int i = 2; i <= reference.getY() - feet.getY(); i++) {
            BlockPos above = feet.above(i);
            if (!level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** Ordem vertical 0, +1, -1, +2, -2 ... : subir é mais seguro que descer. */
    private static int verticalOffset(int step) {
        if (step == 0) {
            return 0;
        }
        return step % 2 == 1 ? (step + 1) / 2 : -(step / 2);
    }

    /** Testa se os pés podem ocupar {@code feet} (o corpo ocupa {@code feet} e o bloco acima). */
    public static boolean isSafe(ServerLevel level, BlockPos feet, @Nullable Entity entity) {
        BlockPos below = feet.below();
        BlockState ground = level.getBlockState(below);
        if (ground.getCollisionShape(level, below).isEmpty() || !ground.isFaceSturdy(level, below, Direction.UP)) {
            return false;
        }
        if (ground.is(BlockTags.FIRE) || ground.is(BlockTags.CAMPFIRES) || UNSAFE_GROUND.contains(ground.getBlock())) {
            return false;
        }
        if (!isClearForBody(level, feet) || !isClearForBody(level, feet.above())) {
            return false;
        }
        // Nada que possa desmoronar sobre a cabeça logo depois da chegada.
        for (int i = 2; i <= 3; i++) {
            if (level.getBlockState(feet.above(i)).getBlock() instanceof FallingBlock) {
                return false;
            }
        }
        AABB body = new AABB(feet.getX(), feet.getY(), feet.getZ(),
                feet.getX() + 1.0, feet.getY() + 1.8, feet.getZ() + 1.0);
        if (!level.noCollision(entity, body)) {
            return false;
        }
        // O motor de colisão não trata criaturas como obstáculos entre si (jogadores só se empurram),
        // então a consulta acima não vê outro jogador parado no lugar. Ninguém deve surgir dentro
        // de outra criatura ou de um veículo: o espaço precisa estar mesmo vazio.
        return level.getEntities(entity, body, OCCUPANT).isEmpty();
    }

    private static final Predicate<Entity> OCCUPANT = entity ->
            entity.isAlive() && !entity.isSpectator() && (entity instanceof LivingEntity || entity.isVehicle());

    private static boolean isClearForBody(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty()
                && level.getFluidState(pos).isEmpty()
                && !state.is(BlockTags.FIRE)
                && !state.is(BlockTags.CAMPFIRES)
                && !state.is(Blocks.SWEET_BERRY_BUSH)
                && !state.is(Blocks.WITHER_ROSE)
                && !state.is(Blocks.POWDER_SNOW)
                && !state.is(Blocks.COBWEB);
    }
}
