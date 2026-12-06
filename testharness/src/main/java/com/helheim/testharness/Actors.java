package com.helheim.testharness;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Liga e opera os jogadores de teste pelo mesmo caminho que um cliente real usa:
 * {@code PlayerList.placeNewPlayer} no login, {@code PlayerList.remove} na saída (que grava o
 * {@code playerdata}) e os métodos de jogo reais do servidor para agir no mundo.
 */
final class Actors {
    private static final int KEPT_MESSAGES = 16;
    private static final Map<UUID, SinkConnection> CONNECTIONS = new HashMap<>();

    private Actors() {
    }

    /**
     * Conexão de teste, sem soquete. Ela é anexada a um canal Netty embutido (em memória, sem
     * thread de rede): o próprio {@code channelActive} da classe base preenche o canal e registra
     * a conexão nos atributos dele, como aconteceria numa conexão real. Por isso o servidor e o
     * NeoForge consultam a conexão pelos métodos originais, sem sobrescrita. Não há cliente na
     * outra ponta: tudo que seria enviado é descartado, exceto as mensagens de interface, que
     * ficam registradas para o roteiro conferir o que o jogador teria visto.
     */
    static final class SinkConnection extends Connection {
        private final Deque<Component> messages = new ArrayDeque<>();
        private PacketListener listener;
        private ProtocolInfo<?> inboundProtocol;

        SinkConnection() {
            super(PacketFlow.SERVERBOUND);
            new EmbeddedChannel(this);
        }

        /**
         * Registra o protocolo e o listener como a implementação padrão, mas sem reconfigurar o
         * canal para codificar pacotes (ninguém os lê). É o ponto em que o login de teste mais se
         * aproxima de um login real: todo o resto de {@code PlayerList.placeNewPlayer} roda igual.
         */
        @Override
        public <T extends PacketListener> void setupInboundProtocol(ProtocolInfo<T> protocol, T listener) {
            if (protocol.flow() != this.getReceiving()) {
                throw new IllegalStateException("Invalid inbound protocol: " + protocol.id());
            }
            this.inboundProtocol = protocol;
            this.listener = listener;
        }

        @Override
        public PacketListener getPacketListener() {
            return listener;
        }

        @Override
        public ProtocolInfo<?> getInboundProtocol() {
            return inboundProtocol;
        }

        @Override
        public void send(Packet<?> packet, @Nullable PacketSendListener listener, boolean flush) {
            // Sem cliente: só as mensagens de interface são anotadas; o resto é descartado.
            Component message = displayedMessage(packet);
            if (message != null) {
                messages.addLast(message);
                if (messages.size() > KEPT_MESSAGES) {
                    messages.removeFirst();
                }
            }
        }

        @Override
        public void disconnect(DisconnectionDetails details) {
            // Sem soquete para fechar: a conexao embutida segue aberta ate o fim do teste.
        }

        private static Component displayedMessage(Packet<?> packet) {
            if (packet instanceof ClientboundSetActionBarTextPacket actionBar) {
                return actionBar.text();
            }
            // Barra de ações e chat do sistema vão no mesmo pacote; overlay == true é a barra de ações.
            if (packet instanceof ClientboundSystemChatPacket chat) {
                return chat.content();
            }
            return null;
        }
    }

    /**
     * Listener de pacotes do jogador. Um cliente real responde a cada teleporte do servidor com
     * uma confirmação; sem ela o servidor fica esperando e recusa interações. Este listener
     * confirma imediatamente, usando o mesmo manipulador que o cliente acionaria.
     */
    static final class HarnessListener extends ServerGamePacketListenerImpl {
        private int teleports;

        HarnessListener(MinecraftServer server, Connection connection, ServerPlayer player, CommonListenerCookie cookie) {
            super(server, connection, player, cookie);
        }

        @Override
        public void teleport(double x, double y, double z, float yaw, float pitch, Set<RelativeMovement> relatives) {
            super.teleport(x, y, z, yaw, pitch, relatives);
            teleports++;
            handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(teleports));
        }
    }

    static UUID offlineUuid(String name) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
    }

    /** Login pelo pipeline real: carrega o playerdata do disco se ele já existir. */
    static ServerPlayer join(MinecraftServer server, String name) {
        GameProfile profile = new GameProfile(offlineUuid(name), name);
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new ServerPlayer(server, server.overworld(), profile, ClientInformation.createDefault());
        SinkConnection connection = new SinkConnection();
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        // Troca pelo listener de teste, que confirma os teleportes do servidor como um cliente faria.
        player.connection = new HarnessListener(server, connection, player, cookie);
        synchronized (CONNECTIONS) {
            CONNECTIONS.put(player.getUUID(), connection);
        }
        return player;
    }

    /** Mesmo caminho de uma desconexão real: grava o playerdata e remove o jogador. */
    static void leave(MinecraftServer server, ServerPlayer player) {
        if (isOnline(server, player)) {
            server.getPlayerList().remove(player);
        }
    }

    static boolean isOnline(MinecraftServer server, ServerPlayer player) {
        return server.getPlayerList().getPlayer(player.getUUID()) == player;
    }

    /** Move o jogador dentro da dimensão atual (equivalente a caminhar até lá). */
    static void place(ServerPlayer player, Vec3 feet) {
        player.teleportTo(feet.x, feet.y, feet.z);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0F;
        player.setOnGround(true);
    }

    /**
     * Vira o jogador para o bloco alvo e devolve o resultado do traçado de visada (como o
     * cliente faz antes de agir), ou {@code null} se o alvo não está à vista ou fora do alcance.
     */
    @Nullable
    static BlockHitResult aim(ServerPlayer player, BlockPos target) {
        Vec3 eye = player.getEyePosition();
        // Mira um pouco abaixo do topo: funciona para blocos cheios e para a fogueira (7/16 de altura).
        Vec3 to = Vec3.atBottomCenterOf(target).add(0, 0.4, 0).subtract(eye);
        if (to.lengthSqr() < 1.0E-6) {
            return null;
        }
        Vec3 dir = to.normalize();
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
        float pitch = (float) Math.toDegrees(-Math.asin(Mth.clamp(dir.y, -1.0, 1.0)));
        look(player, yaw, pitch);
        Vec3 end = eye.add(dir.scale(player.blockInteractionRange() + 0.5));
        BlockHitResult hit = player.level().clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(target) && player.canInteractWithBlock(target, 0.0)) {
            return hit;
        }
        return null;
    }

    static String describe(BlockHitResult hit) {
        return hit.getBlockPos() + " face " + hit.getDirection()
                + String.format(" em (%.3f, %.3f, %.3f)", hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
    }

    /**
     * Clique com o botão direito em um bloco, na mesma ordem de tentativas do cliente real
     * ({@code Minecraft.startUseItem} do 1.21.1, caso "bloco na mira"): para cada mão, primeiro o
     * uso no bloco; se a ação não for consumida (nem falhar), o uso do item daquela mão; a seguir
     * a outra mão.
     *
     * <p>Decide pelo resultado dos métodos de jogo reais do servidor, que são os mesmos que o
     * cliente executa localmente para prever o resultado. Chamar só o uso no bloco, com uma única
     * mão, deixaria passar defeitos de interação — foi assim que a Rodada 1 perdeu o D1.</p>
     */
    static void rightClickBlock(ServerPlayer player, BlockHitResult hit) {
        ServerLevel level = player.serverLevel();
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.isItemEnabled(level.enabledFeatures())) {
                return;
            }
            InteractionResult onBlock = player.gameMode.useItemOn(player, level, stack, hand, hit);
            if (onBlock.consumesAction()) {
                swingIf(player, hand, onBlock);
                return;
            }
            if (onBlock == InteractionResult.FAIL) {
                return;
            }
            if (!stack.isEmpty()) {
                InteractionResult used = player.gameMode.useItem(player, level, stack, hand);
                if (used.consumesAction()) {
                    swingIf(player, hand, used);
                    return;
                }
            }
        }
    }

    private static void swingIf(ServerPlayer player, InteractionHand hand, InteractionResult result) {
        if (result.shouldSwing()) {
            player.swing(hand, true);
        }
    }

    /** Uso do item na mão sem mirar em bloco (arremesso, por exemplo), pelo método real do servidor. */
    static void use(ServerPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.gameMode.useItem(player, player.serverLevel(), stack, hand);
    }

    static void look(ServerPlayer player, float yaw, float pitch) {
        player.absRotateTo(yaw, pitch);
        player.setYHeadRot(yaw);
    }

    static boolean chunkReady(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        return player.serverLevel().getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    // -------------------------------------------------------- mensagens ao jogador

    /** Se o servidor já enviou ao jogador uma mensagem com a chave de tradução dada. */
    static boolean wasTold(ServerPlayer player, String translationKey) {
        for (Component message : messagesOf(player)) {
            if (message.getContents() instanceof TranslatableContents translatable && translatable.getKey().equals(translationKey)) {
                return true;
            }
        }
        return false;
    }

    /** Chaves de tradução das últimas mensagens enviadas ao jogador, na ordem. */
    static List<String> messageKeys(ServerPlayer player) {
        List<String> keys = new ArrayList<>();
        for (Component message : messagesOf(player)) {
            keys.add(message.getContents() instanceof TranslatableContents translatable
                    ? translatable.getKey() : message.getString());
        }
        return keys;
    }

    static void forgetMessages(ServerPlayer player) {
        SinkConnection connection;
        synchronized (CONNECTIONS) {
            connection = CONNECTIONS.get(player.getUUID());
        }
        if (connection != null) {
            connection.messages.clear();
        }
    }

    private static List<Component> messagesOf(ServerPlayer player) {
        SinkConnection connection;
        synchronized (CONNECTIONS) {
            connection = CONNECTIONS.get(player.getUUID());
        }
        return connection == null ? List.of() : new ArrayList<>(connection.messages);
    }
}
