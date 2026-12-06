package com.helheim.testharness;

import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Decide se o servidor é um servidor de teste: só executa um cenário quando existe o arquivo
 * {@code hxt/phase.txt} na pasta do servidor (conteúdo "1" ou "2"). Sem ele, o servidor roda
 * normalmente.
 */
final class ScenarioRunner {
    private static Script active;

    private ScenarioRunner() {
    }

    static void start(MinecraftServer server) {
        Path phaseFile = server.getServerDirectory().resolve("hxt").resolve("phase.txt");
        if (!Files.isRegularFile(phaseFile)) {
            HarnessMod.LOGGER.info("[HXT] sem hxt/phase.txt: servidor em modo normal");
            return;
        }
        String phase;
        try {
            phase = Files.readString(phaseFile, StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            HarnessMod.LOGGER.error("[HXT] nao foi possivel ler {}", phaseFile, e);
            return;
        }
        if (!phase.equals("1") && !phase.equals("2")) {
            HarnessMod.LOGGER.error("[HXT] fase desconhecida '{}' em {}; nada a fazer", phase, phaseFile);
            return;
        }
        HarnessMod.LOGGER.info("[HXT] ===== fase {} iniciada: servidor {} {} =====",
                phase, server.getServerVersion(), server.getWorldData().getLevelName());
        Script script = new Script(server, phase);
        active = script;
        new Scenarios(script, server).run(phase);
    }

    static void tick(ServerTickEvent.Post event) {
        if (active != null) {
            active.tick();
        }
    }
}
