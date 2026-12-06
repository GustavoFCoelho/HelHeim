package com.helheim.testharness;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Contabiliza quantas vezes cada jogador de teste mudou de dimensão. O NeoForge dispara um
 * {@link PlayerChangedDimensionEvent} por mudança: se um teleporte se repetir por engano, a
 * contagem aparece maior do que um.
 */
final class TravelLog {
    private static final Map<UUID, Integer> COUNTS = new ConcurrentHashMap<>();

    private TravelLog() {
    }

    static void record(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            COUNTS.merge(player.getUUID(), 1, Integer::sum);
        }
    }

    static void reset(ServerPlayer player) {
        COUNTS.remove(player.getUUID());
    }

    static int count(ServerPlayer player) {
        return COUNTS.getOrDefault(player.getUUID(), 0);
    }
}
