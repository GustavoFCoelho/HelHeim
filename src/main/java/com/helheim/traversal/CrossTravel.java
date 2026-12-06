package com.helheim.traversal;

import com.helheim.Helheim;
import com.helheim.registry.ModAttachments;
import com.helheim.world.HelheimLevel;
import com.helheim.world.Shelter;
import com.helheim.world.ShelterManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * As duas travessias: a ida para Helheim e a volta para a fogueira de origem.
 *
 * <p>O clique só <b>agenda</b> a travessia; ela roda no tick seguinte, na thread do servidor e
 * fora do canal de interação. Até lá nada é gasto e o jogador pode desistir sem perder nada.
 * Cada jogador só pode ter uma travessia pendente por vez: cliques repetidos no mesmo tick são
 * ignorados em vez de gastar outra pérola ou repetir o teleporte.</p>
 *
 * <p>Nenhuma das duas deposita o jogador fora de uma posição aprovada pelo {@link SafeSpot}, e
 * ambas zeram velocidade, queda, fogo e congelamento depois do teleporte, para que a chegada em
 * si nunca cause dano.</p>
 */
public final class CrossTravel {
    /** Jogadores com travessia agendada e ainda não executada. Acesso só na thread do servidor. */
    private static final Set<UUID> PENDING = new HashSet<>();

    private CrossTravel() {
    }

    // ------------------------------------------------------------ agendamento

    /**
     * Agenda a ida para Helheim.
     *
     * @return {@code false} se já havia uma travessia pendente para o jogador (clique repetido)
     */
    public static boolean scheduleCrossing(ServerPlayer player, InteractionHand hand, BlockPos campfire) {
        if (!PENDING.add(player.getUUID())) {
            return false;
        }
        MinecraftServer server = player.serverLevel().getServer();
        BlockPos origin = campfire.immutable();
        server.tell(new TickTask(server.getTickCount() + 1, () -> {
            try {
                beginCrossing(player, hand, origin);
            } finally {
                PENDING.remove(player.getUUID());
            }
        }));
        return true;
    }

    /**
     * Agenda a volta pela Pira de Retorno.
     *
     * @return {@code false} se já havia uma travessia pendente para o jogador (clique repetido)
     */
    public static boolean scheduleReturn(ServerPlayer player, BlockPos brazier) {
        if (!PENDING.add(player.getUUID())) {
            return false;
        }
        MinecraftServer server = player.serverLevel().getServer();
        BlockPos from = brazier.immutable();
        server.tell(new TickTask(server.getTickCount() + 1, () -> {
            try {
                beginReturn(player, from);
            } finally {
                PENDING.remove(player.getUUID());
            }
        }));
        return true;
    }

    // ------------------------------------------------------------------ ida

    /**
     * Overworld → Helheim. Consome a pérola que ainda está na mão usada no clique, grava o
     * vínculo com essa fogueira e leva o jogador ao abrigo.
     */
    private static void beginCrossing(ServerPlayer player, InteractionHand hand, BlockPos campfire) {
        // Saiu do jogo, morreu ou já foi levado por outra travessia entre o clique e agora: nada a fazer.
        if (!canStillTravel(player) || HelheimLevel.isHelheim(player.level())) {
            return;
        }
        // A pérola precisa continuar na mão usada no clique. Se saiu, não há travessia nem gasto.
        ItemStack pearl = player.getItemInHand(hand);
        if (!pearl.is(Items.ENDER_PEARL)) {
            return;
        }
        MinecraftServer server = player.serverLevel().getServer();
        ServerLevel helheim = HelheimLevel.get(server);
        if (helheim == null) {
            player.sendSystemMessage(Component.translatable("message.helheim.crossing.no_dimension"));
            return;
        }

        ServerLevel origin = player.serverLevel();
        ReturnAnchor anchor = new ReturnAnchor(origin.dimension(), campfire);
        player.setData(ModAttachments.RETURN_ANCHOR, Optional.of(anchor));

        Vec3 spot;
        BlockPos floor;
        try {
            Shelter shelter = ShelterManager.ensureShelter(helheim);
            floor = shelter.floor();
            spot = SafeSpot.find(helheim, shelter.arrival(), player);
        } catch (RuntimeException e) {
            Helheim.LOGGER.error("Falha ao preparar o abrigo de Helheim", e);
            spot = null;
            floor = null;
        }
        if (spot == null) {
            player.removeData(ModAttachments.RETURN_ANCHOR);
            player.sendSystemMessage(Component.translatable("message.helheim.crossing.failed"));
            return;
        }

        // Só agora a pérola é gasta: a travessia vai acontecer de fato.
        int before = pearl.getCount();
        pearl.consume(1, player);
        boolean pearlSpent = pearl.getCount() < before;   // em Criativo a pérola não é gasta

        soulBurst(origin, Vec3.atCenterOf(campfire));
        if (!place(player, helheim, spot, Shelter.ARRIVAL_YAW, 0.0F)) {
            player.removeData(ModAttachments.RETURN_ANCHOR);
            player.sendSystemMessage(Component.translatable("message.helheim.crossing.failed"));
            if (pearlSpent) {
                refundPearl(player);
            }
            return;
        }
        soulBurst(helheim, spot);

        player.sendSystemMessage(Component.translatable("message.helheim.arrived"));
        Helheim.LOGGER.info("{} atravessou para Helheim: origem {} {} -> abrigo {}",
                player.getName().getString(), origin.dimension().location(), campfire, floor);
    }

    /** Se o jogador ainda está em condições de ser levado: online, vivo e dentro do mundo. */
    private static boolean canStillTravel(ServerPlayer player) {
        return !player.isRemoved() && !player.hasDisconnected() && !player.isDeadOrDying();
    }
    /** Devolve a pérola gasta quando o teleporte falha (inventário cheio: derruba aos pés). */
    private static void refundPearl(ServerPlayer player) {
        ItemStack pearl = new ItemStack(Items.ENDER_PEARL);
        if (!player.getInventory().add(pearl)) {
            player.drop(pearl, false);
        }
    }

    // ---------------------------------------------------------------- volta

    /** Helheim → fogueira das almas de origem do jogador. Só funciona de dentro de Helheim. */
    private static void beginReturn(ServerPlayer player, BlockPos brazier) {
        if (!canStillTravel(player) || !HelheimLevel.isHelheim(player.level())) {
            return;
        }
        MinecraftServer server = player.serverLevel().getServer();
        ServerLevel from = player.serverLevel();
        ReturnAnchor anchor = player.getData(ModAttachments.RETURN_ANCHOR).orElse(null);

        ServerLevel target = null;
        Vec3 spot = null;
        BlockPos focus = null;
        if (anchor != null) {
            target = server.getLevel(anchor.dimension());
            if (target != null) {
                focus = anchor.campfire();
                spot = SafeSpot.find(target, focus, player);
            }
        }

        if (spot == null) {
            // Sem vínculo, dimensão de origem sumida ou origem totalmente obstruída:
            // o jogador nunca fica preso. Volta para o ponto de renascimento do mundo.
            target = server.overworld();
            focus = target.getSharedSpawnPos();
            spot = SafeSpot.find(target, focus, player);
            if (spot == null) {
                spot = Vec3.atBottomCenterOf(focus.above());
            }
            player.removeData(ModAttachments.RETURN_ANCHOR);
            player.sendSystemMessage(Component.translatable(
                    anchor == null ? "message.helheim.returned.no_anchor" : "message.helheim.returned.origin_lost"));
        } else {
            player.sendSystemMessage(Component.translatable("message.helheim.returned"));
        }

        soulBurst(from, Vec3.atCenterOf(brazier));
        place(player, target, spot, yawLookingAt(spot, focus), 0.0F);
        soulBurst(target, spot);
        Helheim.LOGGER.info("{} retornou de Helheim por {}: destino {} {}",
                player.getName().getString(), brazier, target.dimension().location(), BlockPos.containing(spot));
    }

    // ------------------------------------------------------------- apoio

    /** Teleporta e neutraliza queda, fogo, afogamento e congelamento. @return se o jogador chegou a ser movido. */
    private static boolean place(ServerPlayer player, ServerLevel target, Vec3 spot, float yaw, float pitch) {
        if (!player.teleportTo(target, spot.x, spot.y, spot.z, Set.of(), yaw, pitch)) {
            Helheim.LOGGER.error("teleportTo falhou para {} destino {}", player.getName().getString(), target.dimension().location());
            return false;
        }
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0F;
        player.setRemainingFireTicks(0);
        player.setAirSupply(player.getMaxAirSupply());
        player.setTicksFrozen(0);
        return true;
    }

    /** Rumo (yaw do Minecraft) para olhar de {@code from} para {@code to}. */
    static float yawLookingAt(Vec3 from, BlockPos to) {
        double dx = to.getX() + 0.5 - from.x;
        double dz = to.getZ() + 0.5 - from.z;
        if (dx * dx + dz * dz < 1.0E-4) {
            return 0.0F;
        }
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }

    /** Explosão de fogo frio, fumaça e som de alma no ponto de partida e de chegada. */
    private static void soulBurst(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 45, 0.35, 0.35, 0.35, 0.04);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 50, 0.4, 0.6, 0.4, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0F, 0.7F);
    }
}
