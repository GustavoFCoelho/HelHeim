package com.helheim.testharness;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.StringJoiner;

/**
 * Verificações independentes do mod sob teste. O cabeça de teste não usa o {@code SafeSpot}
 * do Helheim para julgar se uma chegada foi segura: repete os critérios por conta própria,
 * para que um erro do mod não se esconda atrás do próprio código que o cometeu.
 */
final class Checks {
    private Checks() {
    }

    /**
     * @return {@code null} se o jogador está vivo, em sobrevivência, apoiado em chão sólido, com o
     * corpo livre e sem nenhum efeito nocivo; caso contrário, a descrição do problema.
     */
    static String standingSafely(ServerLevel level, ServerPlayer player) {
        BlockPos feet = player.blockPosition();
        BlockPos below = feet.below();
        BlockState ground = level.getBlockState(below);
        if (player.isDeadOrDying()) {
            return "o jogador morreu";
        }
        if (player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) {
            return "modo de jogo " + player.gameMode.getGameModeForPlayer() + " (esperado sobrevivência)";
        }
        if (feet.getY() <= level.getMinBuildHeight()) {
            return "pés no limite inferior do mundo (" + feet + ")";
        }
        if (!ground.isCollisionShapeFullBlock(level, below)) {
            return "sem chão sólido e cheio abaixo dos pés: " + ground + " em " + below;
        }
        if (ground.is(Blocks.MAGMA_BLOCK) || ground.is(Blocks.CACTUS) || ground.is(BlockTags.FIRE) || ground.is(BlockTags.CAMPFIRES)) {
            return "chão perigoso: " + ground + " em " + below;
        }
        for (int i = 0; i <= 1; i++) {
            BlockPos body = feet.above(i);
            BlockState state = level.getBlockState(body);
            if (!state.getCollisionShape(level, body).isEmpty()) {
                return "corpo dentro de bloco com colisão: " + state + " em " + body;
            }
            if (!level.getFluidState(body).isEmpty()) {
                return "corpo dentro de fluido: " + level.getFluidState(body) + " em " + body;
            }
            if (state.is(BlockTags.FIRE) || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.WITHER_ROSE) || state.is(Blocks.POWDER_SNOW)) {
                return "corpo em bloco nocivo: " + state + " em " + body;
            }
        }
        if (!level.noCollision(player, player.getBoundingBox())) {
            return "colisão com outra entidade";
        }
        if (player.isInWall()) {
            return "sufocando dentro de bloco";
        }
        if (player.isOnFire() || player.getRemainingFireTicks() > 0) {
            return "em chamas";
        }
        if (player.getTicksFrozen() != 0) {
            return "congelando";
        }
        // Vida cheia nao e exigida: dano anterior de outra origem (por exemplo, a queda padrao de uma
        // perola arremessada) nao torna a posicao insegura. O que se exige e estar vivo (acima) e o
        // registro de dano do passo, feito a parte pelo roteiro.
        if (player.getAirSupply() != player.getMaxAirSupply()) {
            return "sem fôlego completo";
        }
        // Apoiado: há colisão logo abaixo dos pés (o jogador não está no ar nem sobre o vazio).
        if (level.noCollision(player, player.getBoundingBox().move(0.0, -0.05, 0.0))) {
            return "no ar, sem apoio logo abaixo dos pés";
        }
        if (player.fallDistance != 0.0F) {
            return "em queda (fallDistance=" + player.fallDistance + ")";
        }
        return null;
    }

    static String position(ServerPlayer player) {
        return player.level().dimension().location()
                + String.format(" (%.3f, %.3f, %.3f)", player.getX(), player.getY(), player.getZ());
    }

    /** Inventário completo em texto canônico: slot:tipo xQuantidade{nome}. */
    static String inventory(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        StringJoiner joiner = new StringJoiner(" | ");
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty()) {
                joiner.add(slot + ":" + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath()
                        + "x" + stack.getCount()
                        + ((stack.get(DataComponents.CUSTOM_NAME) != null) ? "{" + stack.getHoverName().getString() + "}" : "")
                        + (stack.isDamaged() ? "@dano" + stack.getDamageValue() : ""));
            }
        }
        return joiner.toString();
    }

    static int count(ServerPlayer player, Item item) {
        return player.getInventory().countItem(item);
    }
}
