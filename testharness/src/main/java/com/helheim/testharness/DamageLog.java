package com.helheim.testharness;

import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Contabiliza os eventos de dano sofridos por cada jogador de teste. */
final class DamageLog {
    private static final Map<UUID, Integer> COUNTS = new ConcurrentHashMap<>();
    private static final Map<UUID, String> LAST = new ConcurrentHashMap<>();

    private DamageLog() {
    }

    static void record(LivingIncomingDamageEvent event) {
        Entity entity = event.getEntity();
        if (entity.getUUID() != null) {
            COUNTS.merge(entity.getUUID(), 1, Integer::sum);
            LAST.put(entity.getUUID(), event.getSource().getMsgId() + " x" + event.getAmount());
        }
    }

    static void reset(Entity entity) {
        COUNTS.remove(entity.getUUID());
        LAST.remove(entity.getUUID());
    }

    static int count(Entity entity) {
        return COUNTS.getOrDefault(entity.getUUID(), 0);
    }

    static String last(Entity entity) {
        return LAST.getOrDefault(entity.getUUID(), "nenhum");
    }
}
