package com.helheim.world;

import com.helheim.Helheim;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/** A dimensão Helheim ({@code helheim:helheim}), definida em datapack JSON. */
public final class HelheimLevel {
    public static final ResourceKey<Level> HELHEIM = ResourceKey.create(Registries.DIMENSION, Helheim.id("helheim"));

    private HelheimLevel() {
    }

    public static boolean isHelheim(Level level) {
        return level.dimension() == HELHEIM;
    }

    /** O nível Helheim deste servidor, ou {@code null} se o mundo foi criado sem o mod. */
    @Nullable
    public static ServerLevel get(MinecraftServer server) {
        return server.getLevel(HELHEIM);
    }
}
