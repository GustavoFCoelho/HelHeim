package com.helheim.testharness;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cabeça de teste dos cenários de aceite da tarefa M1-T1 (A1–A7 e os defeitos devolvidos pela
 * revisão).
 *
 * <p>Roda apenas no servidor de teste, ao lado do JAR de produção do mod. Liga jogadores pelo
 * pipeline real de login e salvamento do servidor, age pelos métodos de jogo reais seguindo a
 * ordem de tentativas do cliente e registra o resultado de cada verificação. Não tem cliente de
 * rede nem gráfico.</p>
 */
@Mod(HarnessMod.MOD_ID)
public class HarnessMod {
    public static final String MOD_ID = "helheim_harness";
    public static final Logger LOGGER = LoggerFactory.getLogger("HXT");

    public HarnessMod() {
        NeoForge.EVENT_BUS.register(HarnessEvents.class);
    }

    public static final class HarnessEvents {
        @SubscribeEvent
        public static void onServerStarted(ServerStartedEvent event) {
            ScenarioRunner.start(event.getServer());
        }

        @SubscribeEvent
        public static void onServerTick(ServerTickEvent.Post event) {
            ScenarioRunner.tick(event);
        }

        /** Registra todo dano sofrido pelos jogadores de teste (evidência de "chegou sem dano"). */
        @SubscribeEvent
        public static void onIncomingDamage(LivingIncomingDamageEvent event) {
            DamageLog.record(event);
        }

        /** Registra cada mudança de dimensão (evidência de "uma única travessia"). */
        @SubscribeEvent
        public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
            TravelLog.record(event);
        }
    }
}
