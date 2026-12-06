package com.helheim.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Ergue o abrigo de chegada: um pequeno salão de pedra com teto de ardósia, varanda coberta,
 * lampiões e a Pira de Retorno ao fundo. Levanta o próprio alicerce até o terreno, por isso
 * funciona tanto em terra firme quanto saindo de um mar congelado.
 *
 * <p>Todo o abrigo cabe no chunk (0, 0), de modo que a construção só precisa gerar um chunk.
 * A paleta usa apenas blocos do Minecraft, coerente com a referência de atmosfera (pedra
 * cinza, ardósia escura e neve).</p>
 */
public final class ShelterStructure {
    private static final int CLEAR_HEIGHT = 6;
    private static final int FOUNDATION_DEPTH = 14;
    private static final int PORCH_DZ_START = Shelter.HALF + 1;
    private static final int PORCH_DZ_END = Shelter.HALF + 2;
    private static final int PORCH_HALF_WIDTH = 2;
    /** Avisa os clientes sem propagar atualizações de vizinho pelo terreno natural. */
    private static final int FLAGS = Block.UPDATE_CLIENTS;

    private ShelterStructure() {
    }

    /** Ergue o abrigo e devolve sua âncora. Deve ser chamado uma única vez por abrigo. */
    public static Shelter build(ServerLevel level) {
        level.getChunk(Shelter.CENTER_X >> 4, Shelter.CENTER_Z >> 4);

        int top = level.getMinBuildHeight();
        for (int x = Shelter.CENTER_X - Shelter.HALF; x <= Shelter.CENTER_X + Shelter.HALF; x++) {
            for (int z = Shelter.CENTER_Z - Shelter.HALF; z <= Shelter.CENTER_Z + Shelter.HALF; z++) {
                top = Math.max(top, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
            }
        }
        BlockPos floor = new BlockPos(
                Shelter.CENTER_X,
                Mth.clamp(top, level.getMinBuildHeight() + 2, level.getMaxBuildHeight() - 12),
                Shelter.CENTER_Z);

        clear(level, floor);
        foundationAndFloor(level, floor);
        walls(level, floor);
        roof(level, floor);
        furnishings(level, floor);
        return new Shelter(floor);
    }

    /** Remove terreno, vegetação e líquidos da área que o abrigo vai ocupar. */
    private static void clear(ServerLevel level, BlockPos floor) {
        for (int dx = -Shelter.HALF; dx <= Shelter.HALF; dx++) {
            for (int dz = -Shelter.HALF; dz <= Shelter.HALF; dz++) {
                for (int dy = 0; dy < CLEAR_HEIGHT; dy++) {
                    BlockPos pos = at(floor, dx, dy, dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
                    }
                }
            }
        }
        for (int dx = -PORCH_HALF_WIDTH; dx <= PORCH_HALF_WIDTH; dx++) {
            for (int dz = PORCH_DZ_START; dz <= PORCH_DZ_END; dz++) {
                for (int dy = 0; dy < 4; dy++) {
                    level.setBlock(at(floor, dx, dy, dz), Blocks.AIR.defaultBlockState(), FLAGS);
                }
            }
        }
    }

    /** Piso do salão e alicerce que desce até encontrar o terreno firme. */
    private static void foundationAndFloor(ServerLevel level, BlockPos floor) {
        for (int dx = -Shelter.HALF; dx <= Shelter.HALF; dx++) {
            for (int dz = -Shelter.HALF; dz <= Shelter.HALF; dz++) {
                boolean interior = Math.abs(dx) <= 3 && Math.abs(dz) <= 3;
                BlockState surface = interior
                        ? (dx == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState()
                        : stoneBrick(floor, dx, -1, dz);
                level.setBlock(at(floor, dx, -1, dz), surface, FLAGS);
                foundation(level, floor, dx, dz);
            }
        }
        for (int dx = -PORCH_HALF_WIDTH; dx <= PORCH_HALF_WIDTH; dx++) {
            for (int dz = PORCH_DZ_START; dz <= PORCH_DZ_END; dz++) {
                level.setBlock(at(floor, dx, -1, dz), stoneBrick(floor, dx, -1, dz), FLAGS);
                foundation(level, floor, dx, dz);
            }
        }
    }

    private static void foundation(ServerLevel level, BlockPos floor, int dx, int dz) {
        for (int dy = -2; dy > -FOUNDATION_DEPTH; dy--) {
            BlockPos pos = at(floor, dx, dy, dz);
            if (level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)) {
                break;
            }
            level.setBlock(pos, stoneBrick(floor, dx, dy, dz), FLAGS);
        }
    }

    private static void walls(ServerLevel level, BlockPos floor) {
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != 4) {
                        continue;
                    }
                    BlockState state;
                    boolean corner = Math.abs(dx) == 4 && Math.abs(dz) == 4;
                    boolean door = dx == 0 && dz == Shelter.DOOR_DZ && dy <= 1;
                    boolean window = dy == 1 && ((Math.abs(dz) == 4 && Math.abs(dx) == 2) || (Math.abs(dx) == 4 && Math.abs(dz) == 2));
                    if (door) {
                        state = Blocks.AIR.defaultBlockState();
                    } else if (corner) {
                        state = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                    } else if (window) {
                        boolean alongX = Math.abs(dz) == 4;
                        state = Blocks.IRON_BARS.defaultBlockState()
                                .setValue(CrossCollisionBlock.EAST, alongX)
                                .setValue(CrossCollisionBlock.WEST, alongX)
                                .setValue(CrossCollisionBlock.NORTH, !alongX)
                                .setValue(CrossCollisionBlock.SOUTH, !alongX);
                    } else {
                        state = stoneBrick(floor, dx, dy, dz);
                    }
                    level.setBlock(at(floor, dx, dy, dz), state, FLAGS);
                }
            }
        }
    }

    private static void roof(ServerLevel level, BlockPos floor) {
        for (int dx = -Shelter.HALF; dx <= Shelter.HALF; dx++) {
            for (int dz = -Shelter.HALF; dz <= Shelter.HALF; dz++) {
                int ring = Math.max(Math.abs(dx), Math.abs(dz));
                BlockState state;
                if (ring == Shelter.HALF) {
                    state = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
                } else if (hash(floor, dx, 3, dz) % 100 < 15) {
                    state = Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState();
                } else {
                    state = Blocks.DEEPSLATE_TILES.defaultBlockState();
                }
                level.setBlock(at(floor, dx, 3, dz), state, FLAGS);
            }
        }
    }

    private static void furnishings(ServerLevel level, BlockPos floor) {
        level.setBlock(floor.offset(0, 0, Shelter.BRAZIER_DZ),
                com.helheim.registry.ModBlocks.RETURN_BRAZIER.get().defaultBlockState()
                        .setValue(com.helheim.block.ReturnBrazierBlock.FACING, Direction.SOUTH), FLAGS);

        BlockState hangingLantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        level.setBlock(at(floor, -3, 2, 3), hangingLantern, FLAGS);
        level.setBlock(at(floor, 3, 2, 3), hangingLantern, FLAGS);

        level.setBlock(at(floor, -3, 0, -3),
                Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH), FLAGS);
        level.setBlock(at(floor, 3, 0, -3), Blocks.CRAFTING_TABLE.defaultBlockState(), FLAGS);

        for (int dx : new int[]{-PORCH_HALF_WIDTH, PORCH_HALF_WIDTH}) {
            level.setBlock(at(floor, dx, 0, PORCH_DZ_START), Blocks.DARK_OAK_FENCE.defaultBlockState(), FLAGS);
            level.setBlock(at(floor, dx, 1, PORCH_DZ_START), Blocks.DARK_OAK_FENCE.defaultBlockState(), FLAGS);
            level.setBlock(at(floor, dx, 2, PORCH_DZ_START), Blocks.LANTERN.defaultBlockState(), FLAGS);
        }
    }

    private static BlockPos at(BlockPos floor, int dx, int dy, int dz) {
        return new BlockPos(floor.getX() + dx, floor.getY() + dy, floor.getZ() + dz);
    }

    /** Tijolos de pedra com variação determinística pela posição (mesmo resultado em toda execução). */
    private static BlockState stoneBrick(BlockPos floor, int dx, int dy, int dz) {
        int roll = hash(floor, dx, dy, dz) % 100;
        Block block;
        if (roll < 68) {
            block = Blocks.STONE_BRICKS;
        } else if (roll < 86) {
            block = Blocks.CRACKED_STONE_BRICKS;
        } else if (roll < 93) {
            block = Blocks.CHISELED_STONE_BRICKS;
        } else {
            block = Blocks.DEEPSLATE_BRICKS;
        }
        return block.defaultBlockState();
    }

    private static int hash(BlockPos floor, int dx, int dy, int dz) {
        int h = (floor.getX() + dx) * 73856093
                ^ (floor.getY() + dy) * 19349663
                ^ (floor.getZ() + dz) * 83492791;
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        h ^= h >>> 15;
        return h & 0x7fffffff;
    }
}
