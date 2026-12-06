package com.helheim.testharness;

import com.helheim.registry.ModAttachments;
import com.helheim.registry.ModBlocks;
import com.helheim.traversal.ReturnAnchor;
import com.helheim.world.HelheimLevel;
import com.helheim.world.Shelter;
import com.helheim.world.ShelterData;
import com.helheim.world.ShelterManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Os cenários de aceite da tarefa M1-T1: critérios A1–A7 e os defeitos devolvidos pela revisão
 * da Rodada 1 (D1, D3 e a lacuna L1). D2 (camada de recorte) é conferido nos recursos do JAR pelo
 * orquestrador, fora do servidor.
 *
 * <p><b>Fase 1</b> (primeiro processo do servidor): A2 e A3 até o desligamento — A atravessa,
 * coloca o bloco marcador, fica em Helheim e o servidor é encerrado e salvo.</p>
 *
 * <p><b>Fase 2</b> (processo novo, mundo recarregado do disco): A3 (conferência após o
 * reinício), A4, D1, D3, A5, L1, A6, A7 e os cenários adicionais de risco.</p>
 */
final class Scenarios {
    private static final String NAME_A = "Hx_JogadorA";
    private static final String NAME_B = "Hx_JogadorB";
    private static final String NAME_C = "Hx_JogadorC";
    private static final String NAME_D = "Hx_JogadorD";
    private static final int PEARL_SLOT = 3;
    private static final int MARKER_ITEM_SLOT = 4;
    /** Oito slots da barra têm itens; este fica vazio de propósito (mão principal vazia para a Pira de Retorno). */
    private static final int EMPTY_SLOT = 8;
    private static final int SPARE_PEARL_SLOT = 10;
    private static final int OFFHAND_SLOT = 40;
    /** Slot vazio da bolsa usado para guardar o escudo enquanto a mão secundária fica vazia. */
    private static final int SHIELD_PARKING_SLOT = 12;
    private static final String HINT_KEY = "message.helheim.return_brazier.hand_not_empty";
    private static final int PEARLS_IN_HAND_A = 3;
    private static final int PEARLS_IN_PACK_A = 5;

    private final Script s;
    private final MinecraftServer server;
    private final Path stateFile;

    private ServerPlayer a;
    private ServerPlayer b;
    private ServerPlayer c;
    private ServerPlayer d;
    private BlockPos f1;
    private BlockPos f2;
    private BlockPos marker;
    private BlockPos shelterFloor;
    private Vec3 savedPosA;
    private Vec3 posAWhileAway;
    private Vec3 throwOrigin;
    private String expectedA;
    private String expectedB;
    private int fingerprint;
    private int pearlsBeforeSneak;
    private int emeraldsAtClick;
    private final StringBuilder flight = new StringBuilder();
    private int flightTicks;

    Scenarios(Script script, MinecraftServer server) {
        this.s = script;
        this.server = server;
        this.stateFile = server.getServerDirectory().resolve("hxt").resolve("state.properties");
    }

    void run(String phase) {
        s.onShutdown(() -> {
            for (ServerPlayer player : new ServerPlayer[]{a, b, c, d}) {
                if (player != null) {
                    Actors.leave(server, player);
                }
            }
            server.saveEverything(false, true, true);
        });
        if (phase.equals("1")) {
            phase1();
        } else {
            phase2();
        }
    }

    // ================================================================ FASE 1

    private void phase1() {
        s.check("A2.1 fogueira das almas 1 acesa no Overworld", () -> {
            BlockPos spawn = server.overworld().getSharedSpawnPos();
            f1 = prepareCampfire(server.overworld(), spawn.getX() + 40, spawn.getZ() + 40);
            return "fogueira 1 em " + fmt(f1) + " (Overworld), bloco " + server.overworld().getBlockState(f1);
        });
        s.delay(10);
        s.check("A2.2 jogador A entra em sobrevivencia com inventario conhecido", () -> {
            a = Actors.join(server, NAME_A);
            a.setGameMode(GameType.SURVIVAL);
            equipKnownInventory(a, "A", PEARLS_IN_HAND_A, PEARLS_IN_PACK_A);
            a.getInventory().selected = PEARL_SLOT;
            expectedA = Checks.inventory(a);
            Actors.place(a, standingSpot(server.overworld(), f1, 0, 2));
            DamageLog.reset(a);
            TravelLog.reset(a);
            return "UUID " + Actors.offlineUuid(NAME_A) + "; modo " + mode(a) + "; a 2 blocos ao sul da fogueira 1; inventario: " + expectedA;
        });
        s.waitFor("terreno da fogueira 1", () -> Actors.chunkReady(a), 200);
        s.delay(10);
        s.check("A2.3 jogador A usa a perola do End na fogueira das almas 1", () -> {
            String problem = Checks.standingSafely(a.serverLevel(), a);
            s.require(problem == null, "A nao esta em posicao segura antes do uso: " + problem);
            return usePearlOn(a, f1);
        });
        s.delay(30);
        s.check("A2.4 A chega vivo e em seguranca ao abrigo em Helheim, preservando o inventario esperado", () -> {
            expectedA = consume(expectedA, PEARL_SLOT, 1);
            return checkArrival(a, expectedA, "A", f1);
        });

        s.check("A3.1 jogador A coloca um bloco identificavel junto ao abrigo", () -> {
            Shelter shelter = shelter();
            Actors.place(a, Vec3.atBottomCenterOf(shelter.door()));
            a.getInventory().selected = MARKER_ITEM_SLOT;
            BlockPos support = shelter.door().east().south().below();
            marker = support.above();
            BlockHitResult hit = Actors.aim(a, support);
            s.require(hit != null && hit.getDirection() == Direction.UP,
                    "A nao ve o piso da varanda " + fmt(support) + " a partir de " + Checks.position(a));
            Actors.rightClickBlock(a, hit);
            return "A usa o bloco de esmeralda sobre o piso da varanda, em " + Actors.describe(hit) + " (piso do abrigo " + fmt(shelter.floor()) + ")";
        });
        s.delay(10);
        s.check("A3.2 bloco marcador fixado junto ao abrigo", () -> {
            ServerLevel level = a.serverLevel();
            s.require(level.getBlockState(marker).is(Blocks.EMERALD_BLOCK),
                    "bloco marcador nao encontrado em " + fmt(marker) + ": " + level.getBlockState(marker));
            expectedA = consume(expectedA, MARKER_ITEM_SLOT, 1);
            s.require(Checks.inventory(a).equals(expectedA), "inventario de A inesperado apos colocar o bloco: " + Checks.inventory(a));
            shelterFloor = shelter().floor();
            fingerprint = fingerprint(level, shelterFloor);
            Files.createDirectories(stateFile.getParent());
            Files.writeString(stateFile.getParent().resolve("shelter-blocks-phase1.txt"), snapshot(level, shelterFloor), StandardCharsets.UTF_8);
            return "bloco de esmeralda em " + fmt(marker) + ", na varanda em frente a porta; assinatura do abrigo " + fingerprint;
        });
        s.check("A3.3 salvar com o jogador A ainda em Helheim e encerrar o servidor", () -> {
            savedPosA = a.position();
            saveState();
            Actors.leave(server, a);
            server.saveEverything(false, true, true);
            Path world = server.getWorldPath(LevelResource.ROOT);
            Path playerData = playerDataFile(Actors.offlineUuid(NAME_A));
            Path region = helheimFolder(world).resolve("region/r.0.0.mca");
            Path shelterData = helheimFolder(world).resolve("data/helheim_shelter.dat");
            s.require(isNonEmpty(playerData), "playerdata de A nao foi gravado em " + playerData);
            s.require(isNonEmpty(region), "regiao do abrigo nao foi gravada em " + region);
            s.require(isNonEmpty(shelterData), "dados do abrigo nao foram gravados em " + shelterData);
            return "A permanece em Helheim em " + fmt(savedPosA) + "; A desconectou (mesmo caminho de uma saida real, que grava o playerdata); "
                    + "save-all concluido. Em disco: playerdata " + Files.size(playerData) + " bytes; regiao r.0.0.mca de Helheim "
                    + Files.size(region) + " bytes; dados do abrigo " + Files.size(shelterData) + " bytes";
        });
        s.end();
    }

    // ================================================================ FASE 2

    private void phase2() {
        // ---------------------------------------------------------- A3 (depois do reinício)
        s.check("A3.4 estado gravado pela fase 1 recuperado", () -> {
            loadState();
            return "A estava em " + fmt(savedPosA) + " (Helheim); bloco marcador em " + fmt(marker) + "; fogueira 1 em " + fmt(f1)
                    + "; assinatura do abrigo " + fingerprint;
        });
        s.delay(5);
        s.check("A3.5 jogador A reconecta ao servidor reiniciado", () -> {
            a = Actors.join(server, NAME_A);
            DamageLog.reset(a);
            TravelLog.reset(a);
            return "login de A (UUID " + Actors.offlineUuid(NAME_A) + ") pelo pipeline real: " + Checks.position(a) + "; modo " + mode(a);
        });
        s.waitFor("chunk do abrigo recarregado do disco", () -> Actors.chunkReady(a), 600);
        s.delay(40);
        s.check("A3.6 apos o reinicio: posicao segura em Helheim, inventario, bloco marcador e vinculo preservados", () -> {
            ServerLevel level = a.serverLevel();
            s.require(HelheimLevel.isHelheim(level), "apos o reinicio A nao esta mais em Helheim: " + Checks.position(a));
            double drift = a.position().distanceTo(savedPosA);
            s.require(drift < 0.01, "posicao de A mudou com o reinicio: era " + fmt(savedPosA) + ", agora " + Checks.position(a));
            String problem = Checks.standingSafely(level, a);
            s.require(problem == null, "posicao de A insegura apos o reinicio: " + problem);
            s.require(DamageLog.count(a) == 0, "A sofreu dano apos o reinicio: " + DamageLog.last(a));
            String actual = Checks.inventory(a);
            s.require(actual.equals(expectedA), "inventario de A mudou com o reinicio:\n    obtido   " + actual + "\n    esperado " + expectedA);
            s.require(level.getBlockState(marker).is(Blocks.EMERALD_BLOCK), "bloco marcador sumiu de " + fmt(marker) + ": " + level.getBlockState(marker));
            s.require(fingerprint(level, shelterFloor) == fingerprint, "abrigo diferente do que foi salvo");
            requireAnchor(a, f1, "A");
            return "A recarregou em " + Checks.position(a) + " (desvio " + String.format("%.4f", drift) + " do ponto salvo), em posicao segura; inventario identico ao salvo; "
                    + "bloco de esmeralda preservado em " + fmt(marker) + "; vinculo de retorno preservado (fogueira 1 " + fmt(f1) + ")";
        });

        // ---------------------------------------------------------------- A4 + D1
        s.check("A4.1 jogador A vai da porta ate junto da Pira de Retorno", () -> {
            Actors.place(a, Vec3.atBottomCenterOf(shelter().arrival()));
            return "A em " + Checks.position(a) + ", de frente para a pira " + fmt(shelter().brazier());
        });
        s.delay(10);

        s.check("D1.a.1 (D1) mao principal com a picareta, mao secundaria vazia: clique na pira", () -> {
            parkShield(a);
            a.getInventory().selected = 0;
            return guardClick("picareta de diamante na mao principal, mao secundaria vazia");
        });
        s.delay(15);
        s.check("D1.a.2 (D1) a pira nao leva A a lugar algum e exibe a dica", () -> guardHeld("picareta na mao principal, sem nada na secundaria", null));

        s.check("D1.b.1 (D1) mao principal com um bloco colocavel, mao secundaria vazia: clique na pira", () -> {
            a.getInventory().selected = MARKER_ITEM_SLOT;
            emeraldsAtClick = Checks.count(a, Items.EMERALD_BLOCK);
            return guardClick("bloco de esmeralda na mao principal, mao secundaria vazia") + "; esmeraldas no momento do clique: " + emeraldsAtClick;
        });
        s.delay(15);
        s.check("D1.b.2 (D1) nenhum bloco e colocado apoiado na pira", () -> guardHeld("bloco de esmeralda na mao principal", a -> {
            BlockPos above = shelter().brazier().above();
            s.require(helheim().getBlockState(above).isAir(), "um bloco foi colocado sobre a pira: " + helheim().getBlockState(above));
            for (Direction direction : Direction.values()) {
                BlockPos side = shelter().brazier().relative(direction);
                s.require(!helheim().getBlockState(side).is(Blocks.EMERALD_BLOCK), "bloco de esmeralda colocado ao lado da pira, em " + side);
            }
            s.require(Checks.count(a, Items.EMERALD_BLOCK) == emeraldsAtClick,
                    "contagem de esmeraldas mudou: " + emeraldsAtClick + " -> " + Checks.count(a, Items.EMERALD_BLOCK));
            return "nenhum bloco colocado sobre ou ao lado da pira; esmeraldas inalteradas (" + emeraldsAtClick + ")";
        }));

        s.check("D1.c.1 (D1) mao principal com uma perola do End, mao secundaria vazia: clique na pira", () -> {
            a.getInventory().selected = PEARL_SLOT;
            return guardClick("perola do End na mao principal, mao secundaria vazia");
        });
        s.delay(15);
        s.check("D1.c.2 (D1) a perola nao e arremessada nem gasta", () -> guardHeld("perola do End na mao principal", a -> {
            s.require(noPearlsNear(a, 48.0), "uma perola do End foi arremessada");
            s.require(Checks.count(a, Items.ENDER_PEARL) == 7, "contagem de perolas mudou: " + Checks.count(a, Items.ENDER_PEARL));
            return "nenhuma perola arremessada; perolas inalteradas (7)";
        }));

        s.check("D1.c3.1 (D1) mao principal com comida, mao secundaria vazia: clique na pira", () -> {
            a.getInventory().selected = 6;
            return guardClick("bife assado na mao principal, mao secundaria vazia");
        });
        s.delay(15);
        s.check("D1.c3.2 (D1) A nao comeca a comer", () -> guardHeld("bife assado na mao principal", a -> {
            s.require(!a.isUsingItem(), "A comecou a usar o item (comer)");
            s.require(Checks.count(a, Items.COOKED_BEEF) == 16, "contagem de bifes mudou: " + Checks.count(a, Items.COOKED_BEEF));
            return "A nao esta usando o item; bifes inalterados (16)";
        }));

        s.check("D1.d.1 (D1) item nas duas maos: clique na pira", () -> {
            unparkShield(a);
            a.getInventory().selected = 0;
            return guardClick("picareta na mao principal e escudo na secundaria");
        });
        s.delay(15);
        s.check("D1.d.2 (D1) a pira nao leva A a lugar algum e exibe a dica", () -> guardHeld("picareta na mao principal e escudo na secundaria", null));

        s.check("D1.e.1 (D1) agachado, com um bloco na mao principal: clique na pira", () -> {
            a.getInventory().selected = MARKER_ITEM_SLOT;
            a.setShiftKeyDown(true);
            BlockHitResult hit = Actors.aim(a, shelter().brazier());
            s.require(hit != null && hit.getDirection() == Direction.UP, "A nao ve o topo da pira a partir de " + Checks.position(a));
            Actors.rightClickBlock(a, hit);
            a.setShiftKeyDown(false);
            s.require(helheim().getBlockState(shelter().brazier().above()).is(Blocks.EMERALD_BLOCK),
                    "o bloco nao foi colocado apoiado na pira: " + helheim().getBlockState(shelter().brazier().above()));
            return "agachado, clique na face superior da pira em " + Actors.describe(hit) + ": bloco de esmeralda colocado em " + fmt(shelter().brazier().above());
        });
        s.delay(10);
        s.check("D1.e.2 (D1) o bloco e retirado e a pira segue no lugar", () -> {
            helheim().setBlock(shelter().brazier().above(), Blocks.AIR.defaultBlockState(), 3);
            expectedA = consume(expectedA, MARKER_ITEM_SLOT, 1);
            s.require(Checks.inventory(a).equals(expectedA), "inventario de A inesperado: " + Checks.inventory(a) + " x " + expectedA);
            s.require(helheim().getBlockState(shelter().brazier()).is(ModBlocks.RETURN_BRAZIER.get()), "a pira nao esta mais em " + fmt(shelter().brazier()));
            s.require(TravelLog.count(a) == 0 && HelheimLevel.isHelheim(a.serverLevel()), "A deixou Helheim em algum dos cliques de guarda");
            return "bloco de teste removido; pira no lugar; A nunca saiu de Helheim nos cliques de guarda; inventario consistente (esmeraldas "
                    + Checks.count(a, Items.EMERALD_BLOCK) + ")";
        });

        s.check("A4.2 (i) mao principal vazia com escudo na secundaria: a pira responde", () -> {
            s.require(a.getMainHandItem().isEmpty() || a.getInventory().selected != EMPTY_SLOT, "preparacao da mao");
            moveToBrazier(a);
            a.getInventory().selected = EMPTY_SLOT;
            s.require(a.getMainHandItem().isEmpty() && a.getOffhandItem().is(Items.SHIELD), "mao principal deveria estar vazia e a secundaria com o escudo");
            TravelLog.reset(a);
            return "clique em " + clickBrazier(a);
        });
        s.delay(30);
        s.check("A4.3 A retorna em seguranca para junto da fogueira das almas 1, com inventario intacto", () -> {
            s.require(TravelLog.count(a) == 1, "mudancas de dimensao de A: " + TravelLog.count(a));
            return checkReturn(a, expectedA, "A", f1);
        });

        // ---------------------------------------------------------------- D3.a
        s.check("D3.a.1 (D3a) dois cliques com a perola na fogueira 1, dentro do mesmo tick", () -> {
            Actors.place(a, standingSpot(server.overworld(), f1, 0, 2));
            a.getInventory().selected = PEARL_SLOT;
            int before = Checks.count(a, Items.ENDER_PEARL);
            DamageLog.reset(a);
            TravelLog.reset(a);
            BlockHitResult hit = Actors.aim(a, f1);
            s.require(hit != null, "A nao tem linha de visada da fogueira 1 a partir de " + Checks.position(a));
            Actors.rightClickBlock(a, hit);
            Actors.rightClickBlock(a, hit);
            int after = Checks.count(a, Items.ENDER_PEARL);
            s.require(after == before, "perola gasta antes de a travessia acontecer: " + before + " -> " + after);
            return "A com " + before + " perolas; 2 cliques em " + Actors.describe(hit) + " no mesmo tick; logo depois dos cliques: " + after
                    + " perolas, A ainda em " + Checks.position(a);
        });
        s.delay(30);
        s.check("D3.a.2 (D3a) uma unica travessia e uma unica perola gasta", () -> {
            s.require(TravelLog.count(a) == 1, "mudancas de dimensao de A: " + TravelLog.count(a));
            expectedA = consume(expectedA, PEARL_SLOT, 1);
            String arrival = checkArrival(a, expectedA, "A", f1);
            return arrival + " | exatamente uma mudanca de dimensao";
        });
        s.delay(5);
        s.check("D3.a.3 (D3a) A volta", () -> moveToBrazierAndClick(a));
        s.delay(30);
        s.check("D3.a.4 (D3a) A de volta junto da fogueira 1", () -> {
            s.require(TravelLog.count(a) == 1, "mudancas de dimensao de A: " + TravelLog.count(a));
            return checkReturn(a, expectedA, "A", f1);
        });

        // ------------------------------------------------- D3.a: desconexão antes da travessia
        s.check("D3.a2.1 (D3a) jogador D clica na fogueira e sai do jogo dentro do mesmo tick", () -> {
            d = Actors.join(server, NAME_D);
            d.setGameMode(GameType.SURVIVAL);
            d.getInventory().setItem(PEARL_SLOT, new ItemStack(Items.ENDER_PEARL, 3));
            Actors.place(d, standingSpot(server.overworld(), f1, 0, 2));
            d.getInventory().selected = PEARL_SLOT;
            BlockHitResult hit = Actors.aim(d, f1);
            s.require(hit != null, "D nao tem linha de visada da fogueira 1 a partir de " + Checks.position(d));
            UUID uuid = d.getUUID();
            Actors.rightClickBlock(d, hit);
            Actors.leave(server, d);
            d = null;
            return "D (UUID " + uuid + "), com 3 perolas, clicou em " + Actors.describe(hit) + " e foi desconectado no mesmo tick, antes da travessia";
        });
        s.delay(15);
        s.check("D3.a2.2 (D3a) a travessia nao aconteceu e nada se perdeu: o playerdata em disco tem as 3 perolas", () -> {
            Path file = playerDataFile(Actors.offlineUuid(NAME_D));
            s.require(Files.isRegularFile(file), "playerdata de D nao foi gravado em " + file);
            CompoundTag tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            int pearls = countInPlayerData(tag, "minecraft:ender_pearl");
            s.require(pearls == 3, "perolas no playerdata de D: " + pearls);
            s.require(tag.getString("Dimension").equals("minecraft:overworld"), "dimensao salva de D: " + tag.getString("Dimension"));
            return "playerdata de D em disco: dimensao " + tag.getString("Dimension") + ", " + pearls + " perolas (nada foi gasto)";
        });
        s.delay(5);
        s.check("D3.a2.3 (D3a) D reconecta no Overworld com as 3 perolas", () -> {
            d = Actors.join(server, NAME_D);
            String place = Checks.position(d);
            int pearls = Checks.count(d, Items.ENDER_PEARL);
            s.require(d.serverLevel() == server.overworld(), "D nao esta no Overworld: " + place);
            s.require(pearls == 3, "perolas de D ao reconectar: " + pearls);
            Actors.leave(server, d);
            d = null;
            return "D reconectou em " + place + " com " + pearls + " perolas e saiu do teste";
        });

        // ---------------------------------------------------------------- A5
        s.check("A5.1 fogueira das almas 2 acesa em coordenadas distintas", () -> {
            posAWhileAway = a.position();
            BlockPos spawn = server.overworld().getSharedSpawnPos();
            f2 = prepareCampfire(server.overworld(), spawn.getX() - 48, spawn.getZ() + 64);
            return "fogueira 2 em " + fmt(f2) + ", a " + (int) Math.round(Math.hypot(f2.getX() - f1.getX(), f2.getZ() - f1.getZ()))
                    + " blocos da fogueira 1 " + fmt(f1) + "; A segue no Overworld em " + Checks.position(a);
        });
        s.delay(10);
        s.check("A5.2 jogador B entra depois, pela fogueira 2, com uma unica perola", () -> {
            b = Actors.join(server, NAME_B);
            b.setGameMode(GameType.SURVIVAL);
            equipKnownInventory(b, "B", 1, 0);
            b.getInventory().selected = PEARL_SLOT;
            expectedB = Checks.inventory(b);
            Actors.place(b, standingSpot(server.overworld(), f2, 0, 2));
            DamageLog.reset(b);
            TravelLog.reset(b);
            return "UUID " + Actors.offlineUuid(NAME_B) + "; modo " + mode(b) + "; inventario: " + expectedB;
        });
        s.waitFor("terreno da fogueira 2", () -> Actors.chunkReady(b), 200);
        s.delay(10);
        s.check("A5.3 jogador B usa a unica perola na fogueira 2", () -> usePearlOn(b, f2) + " (unica perola de B)");
        s.delay(30);
        s.check("A5.4 B chega em seguranca ao abrigo; o retorno e as modificacoes de A nao sao tocados", () -> {
            expectedB = consume(expectedB, PEARL_SLOT, 1);
            String arrival = checkArrival(b, expectedB, "B", f2);
            s.require(Checks.count(b, Items.ENDER_PEARL) == 0, "B deveria ter gasto a unica perola");
            s.require(TravelLog.count(b) == 1, "mudancas de dimensao de B: " + TravelLog.count(b));
            requireAnchor(a, f1, "A");
            s.require(a.serverLevel() == server.overworld(), "A deixou o Overworld quando B entrou: " + Checks.position(a));
            s.require(a.position().distanceTo(posAWhileAway) < 0.5, "A se moveu quando B entrou");
            requireMarkerIntact();
            s.require(fingerprint(helheim(), shelterFloor) == fingerprint, "abrigo foi modificado pela entrada de B");
            return arrival + " | B ficou sem nenhuma perola | A segue no Overworld em " + Checks.position(a)
                    + " com o vinculo de retorno na fogueira 1 " + fmt(f1) + "; bloco marcador intacto";
        });
        s.delay(5);
        s.check("A5.5 B vai ate a Pira de Retorno e aciona com a mao vazia", () -> moveToBrazierAndClick(b));
        s.delay(30);
        s.check("A5.6 B retorna em seguranca a fogueira 2; vinculo e bloco de A intactos", () -> {
            s.require(TravelLog.count(b) == 1, "mudancas de dimensao de B: " + TravelLog.count(b));
            String back = checkReturn(b, expectedB, "B", f2);
            requireAnchor(a, f1, "A");
            requireMarkerIntact();
            return back + " | vinculo de A segue na fogueira 1 " + fmt(f1) + "; bloco marcador intacto";
        });

        // Extra: B pela MESMA fogueira usada por A.
        s.check("A5.7 (extra) jogador B atravessa pela mesma fogueira 1 usada por A", () -> {
            b.getInventory().setItem(PEARL_SLOT, new ItemStack(Items.ENDER_PEARL));
            expectedB = Checks.inventory(b);
            Actors.place(b, standingSpot(server.overworld(), f1, 0, 2));
            b.getInventory().selected = PEARL_SLOT;
            return "B recebeu uma perola e foi ate a fogueira 1 " + fmt(f1) + ": " + Checks.position(b);
        });
        s.waitFor("terreno da fogueira 1 para B", () -> Actors.chunkReady(b), 200);
        s.delay(10);
        s.check("A5.8 (extra) B usa a perola na fogueira 1", () -> usePearlOn(b, f1));
        s.delay(30);
        s.check("A5.9 (extra) B chega ao abrigo", () -> {
            expectedB = consume(expectedB, PEARL_SLOT, 1);
            return checkArrival(b, expectedB, "B", f1);
        });
        s.delay(5);
        s.check("A5.10 (extra) B aciona a pira", () -> moveToBrazierAndClick(b));
        s.delay(30);
        s.check("A5.11 (extra) B retorna a fogueira 1; nada de A foi tocado", () -> {
            String back = checkReturn(b, expectedB, "B", f1);
            requireAnchor(a, f1, "A");
            requireMarkerIntact();
            return back + " | vinculo de A segue na fogueira 1; bloco marcador intacto";
        });

        // ---------------------------------------------------------------- L1 + D3.b
        s.check("L1.1 (A5) jogador A entra em Helheim pela fogueira 1, para ficar", () -> {
            Actors.place(a, standingSpot(server.overworld(), f1, 0, 2));
            a.getInventory().selected = PEARL_SLOT;
            return usePearlOn(a, f1);
        });
        s.waitFor("terreno da fogueira 1 para A (L1)", () -> Actors.chunkReady(a), 200);
        s.delay(40);
        s.check("L1.2 (A5) A chega ao abrigo e fica parado no ponto de chegada", () -> {
            expectedA = consume(expectedA, PEARL_SLOT, 1);
            s.require(TravelLog.count(a) == 1, "mudancas de dimensao de A: " + TravelLog.count(a));
            posAWhileAway = a.position();
            return checkArrival(a, expectedA, "A", f1) + " | A fica em Helheim";
        });
        s.check("L1.3a (A5) jogador B recebe uma perola e vai ate a fogueira 2", () -> {
            b.getInventory().setItem(PEARL_SLOT, new ItemStack(Items.ENDER_PEARL));
            expectedB = Checks.inventory(b);
            Actors.place(b, standingSpot(server.overworld(), f2, 0, 2));
            b.getInventory().selected = PEARL_SLOT;
            return "B recebeu uma perola e foi ate a fogueira 2 " + fmt(f2) + ": " + Checks.position(b);
        });
        s.waitFor("terreno da fogueira 2 para B (L1)", () -> Actors.chunkReady(b), 200);
        s.delay(10);
        s.check("L1.3b (A5) com A ainda em Helheim, jogador B usa a perola na fogueira 2", () -> {
            s.require(HelheimLevel.isHelheim(a.serverLevel()), "A deveria ainda estar em Helheim: " + Checks.position(a));
            return usePearlOn(b, f2);
        });
        s.delay(30);
        s.check("L1.4 (A5) A e B estao em Helheim ao mesmo tempo, cada um em seu lugar e com seu vinculo", () -> {
            expectedB = consume(expectedB, PEARL_SLOT, 1);
            String arrival = checkArrival(b, expectedB, "B", f2);
            s.require(HelheimLevel.isHelheim(a.serverLevel()), "A nao esta em Helheim: " + Checks.position(a));
            s.require(a.position().distanceTo(posAWhileAway) < 0.01, "A se moveu quando B chegou");
            s.require(!a.getBoundingBox().intersects(b.getBoundingBox()), "B surgiu dentro de A: " + Checks.position(b));
            requireAnchor(a, f1, "A");
            requireMarkerIntact();
            s.require(fingerprint(helheim(), shelterFloor) == fingerprint, "abrigo foi modificado pela entrada de B");
            return arrival + " | A segue em Helheim em " + Checks.position(a) + ", sem sobreposicao com B, com o vinculo na fogueira 1 "
                    + fmt(f1) + "; bloco marcador e abrigo intactos";
        });
        s.check("L1.5 (D3b) B da dois cliques na pira dentro do mesmo tick, com a mao principal vazia", () -> {
            moveToBrazier(b);
            DamageLog.reset(b);
            TravelLog.reset(b);
            BlockHitResult hit = Actors.aim(b, shelter().brazier());
            s.require(hit != null, "B nao ve a pira a partir de " + Checks.position(b));
            Actors.rightClickBlock(b, hit);
            Actors.rightClickBlock(b, hit);
            return "2 cliques em " + Actors.describe(hit) + " no mesmo tick; logo depois: " + Checks.position(b);
        });
        s.delay(30);
        s.check("L1.6 (D3b, A5) B retorna uma unica vez, em seguranca, a fogueira 2; A segue em Helheim", () -> {
            s.require(TravelLog.count(b) == 1, "mudancas de dimensao de B: " + TravelLog.count(b));
            String back = checkReturn(b, expectedB, "B", f2);
            s.require(HelheimLevel.isHelheim(a.serverLevel()), "A deixou Helheim quando B voltou: " + Checks.position(a));
            s.require(a.position().distanceTo(posAWhileAway) < 0.01, "A se moveu quando B voltou");
            requireAnchor(a, f1, "A");
            requireMarkerIntact();
            return back + " | exatamente uma mudanca de dimensao | A segue em Helheim em " + Checks.position(a)
                    + " com o vinculo na fogueira 1; bloco marcador intacto";
        });
        s.check("L1.7 (A5, D1) A prepara a volta com um bloco de esmeralda na mao secundaria", () -> {
            Inventory inventory = a.getInventory();
            inventory.setItem(SHIELD_PARKING_SLOT, inventory.getItem(OFFHAND_SLOT));
            inventory.setItem(OFFHAND_SLOT, new ItemStack(Items.EMERALD_BLOCK));
            ItemStack emeralds = inventory.getItem(MARKER_ITEM_SLOT);
            emeralds.shrink(1);
            if (emeralds.isEmpty()) {
                inventory.setItem(MARKER_ITEM_SLOT, ItemStack.EMPTY);
            }
            expectedA = Checks.inventory(a);
            moveToBrazier(a);
            a.getInventory().selected = EMPTY_SLOT;
            s.require(a.getMainHandItem().isEmpty() && a.getOffhandItem().is(Items.EMERALD_BLOCK), "mao principal deveria estar vazia e a secundaria com o bloco");
            DamageLog.reset(a);
            TravelLog.reset(a);
            return "escudo guardado na bolsa; bloco de esmeralda na mao secundaria; A em " + Checks.position(a) + " de frente para a pira";
        });
        s.check("L1.8 (A5, D1) A, que entrou primeiro, retorna", () -> "clique em " + clickBrazier(a));
        s.delay(30);
        s.check("L1.9 (A5, D1) A retorna em seguranca a fogueira 1; o bloco da mao secundaria nao foi usado", () -> {
            s.require(TravelLog.count(a) == 1, "mudancas de dimensao de A: " + TravelLog.count(a));
            String back = checkReturn(a, expectedA, "A", f1);
            s.require(a.getOffhandItem().is(Items.EMERALD_BLOCK), "o bloco da mao secundaria foi consumido");
            requireMarkerIntact();
            return back + " | exatamente uma mudanca de dimensao; bloco de esmeralda segue na mao secundaria; bloco marcador intacto";
        });
        s.check("L1.10 (arrumacao) escudo de volta a mao secundaria", () -> {
            Inventory inventory = a.getInventory();
            ItemStack shield = inventory.getItem(SHIELD_PARKING_SLOT);
            s.require(shield.is(Items.SHIELD) && inventory.getItem(OFFHAND_SLOT).is(Items.EMERALD_BLOCK), "estado inesperado do inventario antes da troca");
            int emeralds = Checks.count(a, Items.EMERALD_BLOCK);   // inclui o bloco que esta na mao secundaria
            inventory.setItem(OFFHAND_SLOT, shield);
            inventory.setItem(SHIELD_PARKING_SLOT, ItemStack.EMPTY);
            inventory.setItem(MARKER_ITEM_SLOT, new ItemStack(Items.EMERALD_BLOCK, emeralds));
            expectedA = Checks.inventory(a);
            s.require(inventory.getItem(OFFHAND_SLOT).is(Items.SHIELD) && inventory.getItem(SHIELD_PARKING_SLOT).isEmpty(), "troca do escudo falhou");
            s.require(Checks.count(a, Items.EMERALD_BLOCK) == emeralds, "algum bloco de esmeralda se perdeu na troca");
            return "escudo de volta a mao secundaria; " + emeralds + " esmeraldas de volta ao slot " + MARKER_ITEM_SLOT;
        });

        // ---------------------------------------------------------------- A6
        s.check("A6.1 jogador A repete a travessia a partir da fogueira 2", () -> {
            pearlToHand(a);
            expectedA = Checks.inventory(a);
            Actors.place(a, standingSpot(server.overworld(), f2, 0, 2));
            a.getInventory().selected = PEARL_SLOT;
            return "A foi ate a fogueira 2 " + fmt(f2) + ": " + Checks.position(a) + "; perolas: " + Checks.count(a, Items.ENDER_PEARL);
        });
        s.waitFor("terreno da fogueira 2 para A", () -> Actors.chunkReady(a), 200);
        s.delay(10);
        s.check("A6.2 jogador A usa a perola na fogueira das almas 2", () -> usePearlOn(a, f2));
        s.delay(30);
        s.check("A6.3 A chega em seguranca ao abrigo existente, sem destruir modificacoes anteriores", () -> {
            expectedA = consume(expectedA, PEARL_SLOT, 1);
            String arrival = checkArrival(a, expectedA, "A", f2);
            s.require(shelter().floor().equals(shelterFloor), "abrigo foi reconstruido em outro lugar: " + shelter().floor());
            if (fingerprint(a.serverLevel(), shelterFloor) != fingerprint) {
                String before = Files.readString(stateFile.getParent().resolve("shelter-blocks-phase1.txt"), StandardCharsets.UTF_8);
                s.fail("A6.3 A chega ao abrigo existente sem destruir modificacoes anteriores", "assinatura do abrigo mudou: "
                        + describeDifference(before, snapshot(a.serverLevel(), shelterFloor)));
            }
            requireMarkerIntact();
            return arrival + " | abrigo reutilizado (piso " + fmt(shelterFloor) + "), assinatura inalterada, bloco marcador intacto";
        });
        s.delay(5);
        s.check("A6.4 A aciona a pira para voltar", () -> moveToBrazierAndClick(a));
        s.delay(30);
        s.check("A6.5 A retorna em seguranca a fogueira 2, a origem correspondente", () -> {
            String back = checkReturn(a, expectedA, "A", f2);
            double toF1 = Math.hypot(a.getX() - f1.getX(), a.getZ() - f1.getZ());
            s.require(toF1 > 3.0, "A foi levado a fogueira 1 (" + String.format("%.1f", toF1) + " blocos)");
            return back + " | a fogueira 1 fica a " + String.format("%.1f", toF1) + " blocos do ponto de chegada";
        });

        // ---------------------------------------------------------------- A7
        s.check("A7.1 jogador A se afasta de qualquer fogueira", () -> {
            Vec3 spot = prepareRange(server.overworld(), f2.getX(), f2.getZ() - 24);
            Actors.place(a, spot);
            pearlToHand(a);
            expectedA = Checks.inventory(a);
            a.getInventory().selected = PEARL_SLOT;
            throwOrigin = spot;
            return "A em " + Checks.position(a) + ", a " + String.format("%.1f", Math.hypot(spot.x - f2.getX() - 0.5, spot.z - f2.getZ() - 0.5))
                    + " blocos da fogueira mais proxima (" + fmt(f2) + "); " + Checks.count(a, Items.ENDER_PEARL) + " perolas";
        });
        s.waitFor("terreno do arremesso", () -> Actors.chunkReady(a), 200);
        s.delay(10);
        s.check("A7.2 arremesso normal da perola do End, sem mirar nenhum bloco", () -> {
            String problem = Checks.standingSafely(a.serverLevel(), a);
            s.require(problem == null, "A nao esta em posicao segura antes do arremesso: " + problem);
            Actors.look(a, 180.0F, -10.0F);
            int before = Checks.count(a, Items.ENDER_PEARL);
            DamageLog.reset(a);
            TravelLog.reset(a);
            Actors.use(a, InteractionHand.MAIN_HAND);
            List<ThrownEnderpearl> pearls = server.overworld().getEntities(EntityType.ENDER_PEARL, a.getBoundingBox().inflate(4.0), entity -> true);
            s.require(!pearls.isEmpty(), "nenhuma perola arremessada foi criada");
            s.require(Checks.count(a, Items.ENDER_PEARL) == before - 1, "perola nao foi consumida pelo arremesso");
            expectedA = consume(expectedA, PEARL_SLOT, 1);
            flight.setLength(0);
            flightTicks = 0;
            s.observe(() -> {
                if (++flightTicks % 4 == 0) {
                    for (ThrownEnderpearl pearl : server.overworld().getEntities(EntityType.ENDER_PEARL, a.getBoundingBox().inflate(200.0), entity -> true)) {
                        flight.append("t").append(flightTicks).append(String.format("@(%.1f,%.1f,%.1f) ", pearl.getX(), pearl.getY(), pearl.getZ()));
                    }
                    flight.append("A ").append(String.format("(%.1f,%.1f,%.1f) ", a.getX(), a.getY(), a.getZ()));
                }
            });
            return "entidade perola do End criada em " + pearls.get(0).position() + "; perolas " + before + " -> " + Checks.count(a, Items.ENDER_PEARL)
                    + "; A seguem em " + Checks.position(a);
        });
        s.waitFor("perola do End atingir o alvo", () -> noPearlsNear(a, 64.0), 200);
        s.clearObservers();
        s.delay(20);
        s.check("A7.3 arremesso preservado: a perola leva A a um ponto do Overworld, nao a Helheim", () -> {
            s.require(a.serverLevel() == server.overworld(), "um arremesso normal levou A para fora do Overworld: " + Checks.position(a));
            s.require(TravelLog.count(a) == 0, "o arremesso causou mudanca de dimensao");
            s.require(!a.isDeadOrDying(), "A morreu no arremesso");
            double moved = a.position().distanceTo(throwOrigin);
            s.require(moved > 3.0, "A nao foi levado ao ponto de impacto da perola (deslocamento " + String.format("%.2f", moved) + ")");
            String problem = Checks.standingSafely(a.serverLevel(), a);
            return "A foi levado pela perola ate " + Checks.position(a) + " (deslocamento " + String.format("%.2f", moved) + " blocos, dentro do Overworld); "
                    + "eventos de dano apos o arremesso: " + DamageLog.count(a) + " (" + DamageLog.last(a) + "; queda da perola e comportamento padrao); "
                    + "posicao final: " + (problem == null ? "segura" : "avaliacao: " + problem);
        });

        // Guardas do A7.
        s.check("A7.4 (guarda) perola agachado na fogueira acesa preserva o uso padrao", () -> {
            Actors.place(a, standingSpot(server.overworld(), f2, 0, 2));
            pearlToHand(a);
            expectedA = Checks.inventory(a);
            a.getInventory().selected = PEARL_SLOT;
            pearlsBeforeSneak = Checks.count(a, Items.ENDER_PEARL);
            s.require(a.getMainHandItem().is(Items.ENDER_PEARL), "A deveria estar com uma perola na mao para este teste");
            return "A agachado de frente para a fogueira 2 " + fmt(f2) + " com uma perola na mao e " + pearlsBeforeSneak + " no total";
        });
        s.waitFor("terreno da fogueira 2 (guarda)", () -> Actors.chunkReady(a), 200);
        s.delay(10);
        s.check("A7.5 (guarda) botao direito agachado com a perola", () -> {
            a.setShiftKeyDown(true);
            BlockHitResult hit = Actors.aim(a, f2);
            s.require(hit != null, "A nao ve a fogueira 2 a partir de " + Checks.position(a));
            Actors.rightClickBlock(a, hit);
            a.setShiftKeyDown(false);
            return "uso agachado em " + Actors.describe(hit);
        });
        s.delay(30);
        s.check("A7.6 (guarda) agachado nao ha travessia nem consumo", () -> {
            s.require(a.serverLevel() == server.overworld(), "uso agachado abriu a travessia: " + Checks.position(a));
            s.require(TravelLog.count(a) == 0, "mudanca de dimensao com uso agachado");
            s.require(Checks.count(a, Items.ENDER_PEARL) == pearlsBeforeSneak, "uso agachado consumiu perola");
            return "A segue no Overworld em " + Checks.position(a) + "; perolas inalteradas (" + pearlsBeforeSneak + ")";
        });
        s.check("A7.7 (guarda) fogueira apagada nao abre a travessia", () -> {
            ServerLevel level = server.overworld();
            level.setBlock(f2, level.getBlockState(f2).setValue(BlockStateProperties.LIT, false), 3);
            s.require(!level.getBlockState(f2).getValue(BlockStateProperties.LIT), "fogueira 2 nao apagou");
            a.getInventory().selected = PEARL_SLOT;
            BlockHitResult hit = Actors.aim(a, f2);
            s.require(hit != null, "A nao ve a fogueira 2 a partir de " + Checks.position(a));
            Actors.rightClickBlock(a, hit);
            return "fogueira 2 " + fmt(f2) + " apagada; clique com a perola em " + Actors.describe(hit);
        });
        s.delay(30);
        s.check("A7.8 (guarda) fogueira apagada nao ha travessia nem consumo", () -> {
            s.require(a.serverLevel() == server.overworld(), "fogueira apagada abriu a travessia: " + Checks.position(a));
            s.require(TravelLog.count(a) == 0, "mudanca de dimensao com a fogueira apagada");
            s.require(Checks.count(a, Items.ENDER_PEARL) == pearlsBeforeSneak, "fogueira apagada consumiu perola");
            return "A segue no Overworld em " + Checks.position(a) + "; perolas inalteradas (" + pearlsBeforeSneak + ")";
        });

        // ------------------------------------------------ risco 6: origem obstruída ou removida
        s.check("R6.1 (risco 6) jogador A atravessa mais uma vez pela fogueira 2", () -> {
            server.overworld().setBlock(f2, Blocks.SOUL_CAMPFIRE.defaultBlockState(), 3);
            pearlToHand(a);
            expectedA = Checks.inventory(a);
            a.getInventory().selected = PEARL_SLOT;
            Actors.place(a, standingSpot(server.overworld(), f2, 0, 2));
            return "A de frente para a fogueira 2 " + fmt(f2) + " com " + Checks.count(a, Items.ENDER_PEARL) + " perolas";
        });
        s.waitFor("terreno da fogueira 2 (risco 6)", () -> Actors.chunkReady(a), 200);
        s.delay(10);
        s.check("R6.2 (risco 6) A usa a perola na fogueira 2", () -> usePearlOn(a, f2));
        s.delay(30);
        s.check("R6.3 (risco 6) A chega ao abrigo", () -> {
            expectedA = consume(expectedA, PEARL_SLOT, 1);
            return checkArrival(a, expectedA, "A", f2);
        });
        s.check("R6.4 (risco 6) a fogueira 2 e destruida e o lugar da origem fica obstruido por pedra", () -> {
            ServerLevel overworld = server.overworld();
            int filled = 0;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (int dy = 0; dy <= 2; dy++) {
                        overworld.setBlock(f2.offset(dx, dy, dz), Blocks.STONE.defaultBlockState(), 2);
                        filled++;
                    }
                }
            }
            s.require(!overworld.getBlockState(f2).is(Blocks.SOUL_CAMPFIRE), "fogueira 2 nao foi removida");
            return "fogueira 2 removida; " + filled + " blocos de pedra de " + f2 + " a " + f2.offset(1, 2, 1);
        });
        s.delay(5);
        s.check("R6.5 (risco 6) A aciona a pira de dentro do abrigo", () -> moveToBrazierAndClick(a));
        s.delay(30);
        s.check("R6.6 (risco 6) origem obstruida: A volta vivo e em seguranca sobre a obstrucao", () -> {
            ServerLevel overworld = server.overworld();
            s.require(a.serverLevel() == overworld, "A nao voltou ao Overworld: " + Checks.position(a));
            String problem = Checks.standingSafely(overworld, a);
            s.require(problem == null, "retorno inseguro com a origem obstruida: " + problem);
            s.require(DamageLog.count(a) == 0, "A sofreu dano no retorno: " + DamageLog.last(a));
            s.require(Checks.inventory(a).equals(expectedA), "inventario mudou no retorno");
            BlockPos feet = a.blockPosition();
            double horizontal = Math.hypot(feet.getX() - f2.getX(), feet.getZ() - f2.getZ());
            s.require(horizontal <= 8.5, "voltou longe demais da origem obstruida: " + String.format("%.2f", horizontal));
            s.require(!insideBox(feet, f2, 1, 0, 2), "A voltou dentro da pedra");
            return "A em " + Checks.position(a) + ": " + String.format("%.1f", horizontal) + " blocos (na horizontal) e "
                    + (feet.getY() - f2.getY()) + " de altura em relacao ao ponto onde estava a fogueira 2; vivo, sem dano, inventario intacto";
        });

        s.check("R6.7 (risco 6) A atravessa de novo pela fogueira 2, reacesa", () -> {
            ServerLevel overworld = server.overworld();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (int dy = 0; dy <= 2; dy++) {
                        overworld.setBlock(f2.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
            overworld.setBlock(f2, Blocks.SOUL_CAMPFIRE.defaultBlockState(), 3);
            pearlToHand(a);
            expectedA = Checks.inventory(a);
            a.getInventory().selected = PEARL_SLOT;
            Actors.place(a, standingSpot(overworld, f2, 0, 2));
            return "fogueira 2 reacesa em " + fmt(f2) + "; A de frente para ela com " + Checks.count(a, Items.ENDER_PEARL) + " perolas";
        });
        s.delay(10);
        s.check("R6.8 (risco 6) A usa a perola na fogueira 2", () -> usePearlOn(a, f2));
        s.delay(30);
        s.check("R6.9 (risco 6) A chega ao abrigo", () -> {
            expectedA = consume(expectedA, PEARL_SLOT, 1);
            return checkArrival(a, expectedA, "A", f2);
        });
        s.check("R6.10 (risco 6) a origem fica totalmente enterrada: caixa de pedra de 19 x 19 x 13", () -> {
            ServerLevel overworld = server.overworld();
            int filled = 0;
            for (int dx = -9; dx <= 9; dx++) {
                for (int dz = -9; dz <= 9; dz++) {
                    for (int dy = 0; dy <= 12; dy++) {
                        overworld.setBlock(f2.offset(dx, dy, dz), Blocks.STONE.defaultBlockState(), 2);
                        filled++;
                    }
                }
            }
            return filled + " blocos de pedra de " + f2.offset(-9, 0, -9) + " a " + f2.offset(9, 12, 9);
        });
        s.delay(5);
        s.check("R6.11 (risco 6) A aciona a pira", () -> moveToBrazierAndClick(a));
        s.delay(40);
        s.check("R6.12 (risco 6) sem ponto seguro na origem: A volta ao ponto de renascimento do mundo, vivo e sem dano", () -> {
            String back = checkSpawnReturn(a, expectedA, "A");
            s.require(anchor(a) == null, "o vinculo com a origem perdida deveria ter sido limpo");
            return back + " | vinculo com a origem perdida limpo";
        });

        // ------------------------------------------ anti-softlock: jogador sem vínculo
        s.check("S1 (anti-softlock) um terceiro jogador e levado a Helheim sem nunca ter atravessado", () -> {
            c = Actors.join(server, NAME_C);
            c.setGameMode(GameType.SURVIVAL);
            BlockPos arrival = shelter().arrival();
            c.teleportTo(HelheimLevel.get(server), arrival.getX() + 0.5, arrival.getY(), arrival.getZ() + 0.5, Set.of(), Shelter.ARRIVAL_YAW, 0.0F);
            DamageLog.reset(c);
            s.require(anchor(c) == null, "C nao deveria ter vinculo de retorno");
            return "jogador C (UUID " + Actors.offlineUuid(NAME_C) + ", inventario vazio) levado direto a " + Checks.position(c)
                    + " por teleporte de dimensao, sem vinculo de retorno";
        });
        s.waitFor("chunk do abrigo para C", () -> Actors.chunkReady(c), 200);
        s.delay(20);
        s.check("S2 (anti-softlock) C aciona a pira com a mao vazia, sem nenhum item", () -> moveToBrazierAndClick(c));
        s.delay(40);
        s.check("S3 (anti-softlock) sem vinculo, C volta ao ponto de renascimento do Overworld, vivo e sem dano", () ->
                checkSpawnReturn(c, Checks.inventory(c), "C"));
        s.end();
    }

    // ============================================================== verificacoes

    private interface Probe {
        String run(ServerPlayer player);
    }

    private String checkArrival(ServerPlayer p, String expectedInventory, String label, BlockPos expectedOrigin) {
        ServerLevel level = p.serverLevel();
        s.require(HelheimLevel.isHelheim(level), label + " nao chegou a Helheim; esta em " + Checks.position(p));
        String problem = Checks.standingSafely(level, p);
        s.require(problem == null, "chegada insegura de " + label + ": " + problem + " em " + Checks.position(p));
        s.require(DamageLog.count(p) == 0, label + " sofreu dano na travessia: " + DamageLog.last(p));
        Shelter shelter = shelter();
        BlockPos floor = shelter.floor();
        BlockPos feet = p.blockPosition();
        s.require(feet.getY() == floor.getY() && Math.abs(feet.getX() - floor.getX()) <= 3 && Math.abs(feet.getZ() - floor.getZ()) <= 3,
                label + " chegou fora do salao do abrigo: pes " + feet + ", piso " + floor);
        s.require(level.getBlockState(shelter.brazier()).is(ModBlocks.RETURN_BRAZIER.get()),
                "pira de retorno ausente em " + shelter.brazier());
        String actual = Checks.inventory(p);
        s.require(actual.equals(expectedInventory),
                "inventario de " + label + " inesperado apos a travessia:\n    obtido   " + actual + "\n    esperado " + expectedInventory);
        requireAnchor(p, expectedOrigin, label);
        return label + " em " + Checks.position(p) + " (abrigo: piso " + fmt(floor) + ", pira " + fmt(shelter.brazier())
                + "); vivo, sem dano, vida " + p.getHealth() + "; perolas restantes " + Checks.count(p, Items.ENDER_PEARL)
                + "; vinculo de retorno = fogueira em " + fmt(expectedOrigin);
    }

    private String checkReturn(ServerPlayer p, String expectedInventory, String label, BlockPos expectedOrigin) {
        ServerLevel level = p.serverLevel();
        s.require(level == server.overworld(), label + " nao voltou ao Overworld: " + Checks.position(p));
        String problem = Checks.standingSafely(level, p);
        s.require(problem == null, "retorno inseguro de " + label + ": " + problem + " em " + Checks.position(p));
        s.require(DamageLog.count(p) == 0, label + " sofreu dano no retorno: " + DamageLog.last(p));
        String actual = Checks.inventory(p);
        s.require(actual.equals(expectedInventory),
                "inventario de " + label + " inesperado apos o retorno:\n    obtido   " + actual + "\n    esperado " + expectedInventory);
        BlockPos feet = p.blockPosition();
        double horizontal = Math.hypot(feet.getX() - expectedOrigin.getX(), feet.getZ() - expectedOrigin.getZ());
        s.require(horizontal >= 1.0 && horizontal <= 3.0,
                label + " voltou a uma distancia estranha da fogueira: " + String.format("%.2f", horizontal) + " blocos");
        s.require(Math.abs(feet.getY() - expectedOrigin.getY()) <= 1, label + " voltou em altura estranha: pes " + feet + ", fogueira " + expectedOrigin);
        return label + " em " + Checks.position(p) + ", a " + String.format("%.1f", horizontal) + " blocos da fogueira " + fmt(expectedOrigin)
                + "; vivo, sem dano, vida " + p.getHealth() + "; inventario identico ao de antes do retorno";
    }

    /** Volta para o ponto de renascimento do mundo (quando não há origem utilizável). */
    private String checkSpawnReturn(ServerPlayer p, String expectedInventory, String label) {
        ServerLevel level = p.serverLevel();
        s.require(level == server.overworld(), label + " nao voltou ao Overworld: " + Checks.position(p));
        String problem = Checks.standingSafely(level, p);
        s.require(problem == null, "retorno inseguro de " + label + ": " + problem);
        s.require(DamageLog.count(p) == 0, label + " sofreu dano no retorno: " + DamageLog.last(p));
        s.require(Checks.inventory(p).equals(expectedInventory), "inventario de " + label + " mudou no retorno");
        BlockPos spawn = level.getSharedSpawnPos();
        BlockPos feet = p.blockPosition();
        double horizontal = Math.hypot(feet.getX() - spawn.getX(), feet.getZ() - spawn.getZ());
        s.require(horizontal <= 3.0, label + " nao esta junto do ponto de renascimento: " + String.format("%.1f", horizontal) + " blocos");
        return label + " em " + Checks.position(p) + ", a " + String.format("%.1f", horizontal) + " blocos do ponto de renascimento "
                + fmt(spawn) + "; vivo, sem dano, inventario intacto";
    }

    private void requireAnchor(ServerPlayer p, BlockPos expectedOrigin, String label) {
        ReturnAnchor anchor = anchor(p);
        s.require(anchor != null && anchor.dimension() == Level.OVERWORLD && anchor.campfire().equals(expectedOrigin),
                "vinculo de retorno de " + label + " errado: " + describe(anchor) + " (esperado fogueira em " + fmt(expectedOrigin) + ")");
    }

    private void requireMarkerIntact() {
        s.require(helheim().getBlockState(marker).is(Blocks.EMERALD_BLOCK), "bloco marcador nao esta mais em " + fmt(marker));
    }

    // ================================================================ apoio

    /** Guardas do D1: clique na pira com a mão principal ocupada. Só a dica pode acontecer. */
    private String guardClick(String holding) {
        s.require(!a.getMainHandItem().isEmpty(), "a mao principal deveria estar ocupada para este teste");
        s.require(Actors.aim(a, shelter().brazier()) != null, "A nao ve a pira a partir de " + Checks.position(a));
        Actors.forgetMessages(a);
        DamageLog.reset(a);
        TravelLog.reset(a);
        return "segurando " + holding + ": clique em " + clickBrazier(a) + " (fluxo do cliente: bloco, depois item, depois a outra mao)";
    }

    /** Segunda metade das guardas do D1, alguns ticks depois do clique. */
    private String guardHeld(String holding, Probe probe) {
        s.require(HelheimLevel.isHelheim(a.serverLevel()), "a pira levou A a lugar algum: " + Checks.position(a));
        s.require(TravelLog.count(a) == 0, "houve mudanca de dimensao");
        s.require(DamageLog.count(a) == 0, "A sofreu dano: " + DamageLog.last(a));
        s.require(helheim().getBlockState(shelter().brazier()).is(ModBlocks.RETURN_BRAZIER.get()), "a pira mudou de estado");
        s.require(Actors.wasTold(a, HINT_KEY), "a dica de mao ocupada nao foi exibida; mensagens enviadas: " + Actors.messageKeys(a));
        return "segurando " + holding + ": A segue em Helheim " + Checks.position(a) + "; nenhuma travessia; dica de mao ocupada exibida"
                + (probe == null ? "" : "; " + probe.run(a));
    }

    /** Guarda o escudo na bolsa para deixar a mão secundária vazia. */
    private void parkShield(ServerPlayer p) {
        Inventory inventory = p.getInventory();
        inventory.setItem(SHIELD_PARKING_SLOT, inventory.getItem(OFFHAND_SLOT));
        inventory.setItem(OFFHAND_SLOT, ItemStack.EMPTY);
        expectedA = Checks.inventory(p);
        s.require(p.getOffhandItem().isEmpty(), "mao secundaria deveria estar vazia");
    }

    private void unparkShield(ServerPlayer p) {
        Inventory inventory = p.getInventory();
        inventory.setItem(OFFHAND_SLOT, inventory.getItem(SHIELD_PARKING_SLOT));
        inventory.setItem(SHIELD_PARKING_SLOT, ItemStack.EMPTY);
        expectedA = Checks.inventory(p);
        s.require(p.getOffhandItem().is(Items.SHIELD), "escudo nao voltou a mao secundaria");
    }

    /** Botão direito com a pérola do End na mão principal, em uma fogueira das almas, no fluxo do cliente. */
    private String usePearlOn(ServerPlayer p, BlockPos campfire) {
        BlockHitResult hit = Actors.aim(p, campfire);
        s.require(hit != null, p.getGameProfile().getName() + " nao tem linha de visada da fogueira " + fmt(campfire)
                + " a partir de " + Checks.position(p));
        DamageLog.reset(p);
        TravelLog.reset(p);
        Actors.rightClickBlock(p, hit);
        return "clique em " + Actors.describe(hit) + "; partiu de " + Checks.position(p);
    }

    /** Leva o jogador para um ponto livre junto à pira (o ponto de chegada pode estar ocupado por outro jogador). */
    private void moveToBrazier(ServerPlayer p) {
        BlockPos arrival = shelter().arrival();
        for (BlockPos spot : new BlockPos[]{arrival, arrival.east(), arrival.west(), arrival.east(2), arrival.west(2)}) {
            AABB body = new AABB(spot.getX(), spot.getY(), spot.getZ(), spot.getX() + 1.0, spot.getY() + 1.8, spot.getZ() + 1.0);
            if (p.serverLevel().noCollision(p, body)) {
                Actors.place(p, Vec3.atBottomCenterOf(spot));
                return;
            }
        }
        throw new AssertionError("nenhum ponto livre junto a pira para " + p.getGameProfile().getName());
    }

    private String clickBrazier(ServerPlayer p) {
        BlockHitResult hit = Actors.aim(p, shelter().brazier());
        s.require(hit != null, p.getGameProfile().getName() + " nao ve a pira a partir de " + Checks.position(p));
        DamageLog.reset(p);
        TravelLog.reset(p);
        Actors.rightClickBlock(p, hit);
        return Actors.describe(hit);
    }

    /** Vai até junto da Pira de Retorno, deixa a mão principal vazia e aciona. */
    private String moveToBrazierAndClick(ServerPlayer p) {
        moveToBrazier(p);
        p.getInventory().selected = EMPTY_SLOT;
        s.require(p.getMainHandItem().isEmpty(), "mao principal de " + p.getGameProfile().getName() + " deveria estar vazia");
        return p.getGameProfile().getName() + " acionou a pira com a mao principal vazia em " + clickBrazier(p);
    }

    /** Se a mão não tem mais perolas, leva uma do bolso para a mão (preparação, não é uma ação testada). */
    private static void pearlToHand(ServerPlayer p) {
        Inventory inventory = p.getInventory();
        if (inventory.getItem(PEARL_SLOT).isEmpty()) {
            ItemStack spare = inventory.getItem(SPARE_PEARL_SLOT);
            Script.require(!spare.isEmpty(), "sem perolas de reserva para seguir o teste");
            spare.shrink(1);
            if (spare.isEmpty()) {
                inventory.setItem(SPARE_PEARL_SLOT, ItemStack.EMPTY);
            }
            inventory.setItem(PEARL_SLOT, new ItemStack(Items.ENDER_PEARL));
        }
    }

    private ServerLevel helheim() {
        ServerLevel level = HelheimLevel.get(server);
        s.require(level != null, "dimensao Helheim nao existe neste servidor");
        return level;
    }

    private static ReturnAnchor anchor(ServerPlayer player) {
        return player.getData(ModAttachments.RETURN_ANCHOR).orElse(null);
    }

    private static String describe(ReturnAnchor anchor) {
        return anchor == null ? "nenhum" : anchor.dimension().location() + " " + anchor.campfire();
    }

    private Shelter shelter() {
        Shelter shelter = ShelterData.get(helheim()).get(ShelterManager.THRESHOLD_KEY);
        s.require(shelter != null, "abrigo do Limiar nao registrado em Helheim");
        return shelter;
    }

    private Path playerDataFile(UUID uuid) {
        return server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(uuid + ".dat");
    }

    /** Soma a quantidade de um item no inventário gravado em um playerdata (Count é numérico no NBT). */
    private static int countInPlayerData(CompoundTag tag, String itemId) {
        ListTag inventory = tag.getList("Inventory", Tag.TAG_COMPOUND);
        int total = 0;
        for (int i = 0; i < inventory.size(); i++) {
            CompoundTag item = inventory.getCompound(i);
            if (item.getString("id").equals(itemId) && item.get("count") instanceof NumericTag count) {
                total += count.getAsInt();
            }
        }
        return total;
    }

    private static String mode(ServerPlayer player) {
        return player.gameMode.getGameModeForPlayer().getName();
    }

    private static String fmt(Vec3 vec) {
        return String.format("(%.3f, %.3f, %.3f)", vec.x, vec.y, vec.z);
    }

    private static String fmt(BlockPos pos) {
        return "(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";
    }

    private static boolean noPearlsNear(ServerPlayer player, double radius) {
        return player.serverLevel().getEntities(EntityType.ENDER_PEARL, player.getBoundingBox().inflate(radius), entity -> true).isEmpty();
    }

    private static boolean isNonEmpty(Path path) throws IOException {
        return Files.isRegularFile(path) && Files.size(path) > 0;
    }

    private static Path helheimFolder(Path world) {
        return world.resolve("DIMENSIONS/helheim/helheim");
    }

    private static boolean insideBox(BlockPos pos, BlockPos origin, int half, int minY, int maxY) {
        return Math.abs(pos.getX() - origin.getX()) <= half && Math.abs(pos.getZ() - origin.getZ()) <= half
                && pos.getY() - origin.getY() >= minY && pos.getY() - origin.getY() <= maxY;
    }

    /**
     * Volume efetivamente construído pelo abrigo, em deslocamentos a partir do piso: a plataforma
     * de 11 × 11 (até 13 blocos de alicerce para baixo e o teto para cima) e a varanda. O terreno
     * natural em volta fica de fora: ele muda por conta própria (por exemplo, o gelo do mar derrete
     * perto dos lampiões) e não diz respeito a reconstrução do abrigo.
     */
    private static boolean inShelterVolume(int dx, int dy, int dz) {
        if (dy < -13 || dy > 3) {
            return false;
        }
        boolean platform = Math.abs(dx) <= Shelter.HALF && Math.abs(dz) <= Shelter.HALF;
        boolean porch = Math.abs(dx) <= 2 && dz > Shelter.HALF && dz <= Shelter.HALF + 2;
        return platform || porch;
    }

    /** Assinatura estável dos blocos do abrigo (para detectar reconstrução). Neve meteorológica não conta. */
    private static int fingerprint(ServerLevel level, BlockPos floor) {
        int hash = 17;
        for (String line : snapshot(level, floor).split("\n")) {
            hash = hash * 31 + line.hashCode();
        }
        return hash;
    }

    /** Retrato bloco a bloco do abrigo, para explicar uma divergência de assinatura. */
    private static String snapshot(ServerLevel level, BlockPos floor) {
        StringJoiner joiner = new StringJoiner("\n");
        for (int dx = -Shelter.HALF; dx <= Shelter.HALF; dx++) {
            for (int dy = -13; dy <= 3; dy++) {
                for (int dz = -Shelter.HALF; dz <= Shelter.HALF + 2; dz++) {
                    if (!inShelterVolume(dx, dy, dz)) {
                        continue;
                    }
                    BlockPos pos = floor.offset(dx, dy, dz);
                    joiner.add(dx + "," + dy + "," + dz + " " + level.getBlockState(pos));
                }
            }
        }
        return joiner.toString();
    }

    private static String describeDifference(String before, String after) {
        Map<String, String> was = new HashMap<>();
        for (String line : before.split("\n")) {
            was.put(line.substring(0, line.indexOf(' ')), line.substring(line.indexOf(' ') + 1));
        }
        StringJoiner differences = new StringJoiner("; ");
        int count = 0;
        for (String line : after.split("\n")) {
            String key = line.substring(0, line.indexOf(' '));
            String state = line.substring(line.indexOf(' ') + 1);
            String previous = was.remove(key);
            if (previous != null && !previous.equals(state)) {
                if (count++ < 12) {
                    differences.add(key + ": " + previous + " -> " + state);
                }
            }
        }
        for (String key : was.keySet()) {
            if (count++ < 12) {
                differences.add(key + " ausente no retrato atual");
            }
        }
        return count + " posicoes diferentes: " + differences;
    }

    /** Formato de cada token do inventário: {@code slot:idxQuantidade{nome}@danoN}. */
    private static final Pattern TOKEN = Pattern.compile("^(\\d+):([a-z_]+)x(\\d+)(.*)$");

    /** Inventario esperado depois de consumir {@code amount} unidades do item de um slot. */
    private static String consume(String inventory, int slot, int amount) {
        String[] tokens = inventory.split(" \\| ");
        boolean found = false;
        StringJoiner joiner = new StringJoiner(" | ");
        for (String token : tokens) {
            Matcher matcher = TOKEN.matcher(token);
            if (matcher.matches() && Integer.parseInt(matcher.group(1)) == slot) {
                found = true;
                int remaining = Integer.parseInt(matcher.group(3)) - amount;
                Script.require(remaining >= 0, "slot " + slot + " com menos itens do que o esperado: " + inventory);
                if (remaining > 0) {
                    joiner.add(slot + ":" + matcher.group(2) + "x" + remaining + matcher.group(4));
                }
            } else {
                joiner.add(token);
            }
        }
        Script.require(found, "slot " + slot + " sem item no inventario esperado: " + inventory);
        return joiner.toString();
    }

    /** Inventario conhecido: oito slots ocupados e o slot 8 vazio (mão principal vazia). */
    private static void equipKnownInventory(ServerPlayer player, String tag, int pearlsInHand, int pearlsInPack) {
        Inventory inventory = player.getInventory();
        inventory.clearContent();
        inventory.setItem(0, named(Items.DIAMOND_PICKAXE, "Picareta de " + tag));
        inventory.setItem(1, named(Items.IRON_SWORD, "Espada de " + tag));
        inventory.setItem(2, new ItemStack(Blocks.OAK_PLANKS, 32));
        inventory.setItem(PEARL_SLOT, new ItemStack(Items.ENDER_PEARL, pearlsInHand));
        inventory.setItem(MARKER_ITEM_SLOT, new ItemStack(Items.EMERALD_BLOCK, 10));
        inventory.setItem(5, new ItemStack(Items.GOLDEN_APPLE, 2));
        inventory.setItem(6, new ItemStack(Items.COOKED_BEEF, 16));
        inventory.setItem(7, new ItemStack(Blocks.TORCH, 8));
        inventory.setItem(9, new ItemStack(Blocks.COBBLESTONE, 64));
        if (pearlsInPack > 0) {
            inventory.setItem(SPARE_PEARL_SLOT, new ItemStack(Items.ENDER_PEARL, pearlsInPack));
        }
        inventory.setItem(11, new ItemStack(Items.ARROW, 24));
        inventory.setItem(36, new ItemStack(Items.IRON_HELMET));
        inventory.setItem(37, new ItemStack(Items.IRON_CHESTPLATE));
        inventory.setItem(38, new ItemStack(Items.IRON_LEGGINGS));
        inventory.setItem(39, new ItemStack(Items.IRON_BOOTS));
        inventory.setItem(OFFHAND_SLOT, new ItemStack(Items.SHIELD));
        inventory.selected = 0;
    }

    private static ItemStack named(Item item, String name) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return stack;
    }

    /**
     * Prepara o cenário no Overworld: um trecho plano e seco de 5 × 5 com a fogueira das almas
     * acesa no centro. Parte do ponto pedido e procura em espiral (passo de 8 blocos, até 128).
     */
    private BlockPos prepareCampfire(ServerLevel level, int x, int z) {
        BlockPos center = findSite(level, x, z, 2, 2);
        int groundY = flattenArea(level, center.getX(), center.getZ(), 2, 2);
        BlockPos campfire = new BlockPos(center.getX(), groundY + 1, center.getZ());
        level.setBlock(campfire, Blocks.SOUL_CAMPFIRE.defaultBlockState(), 3);
        return campfire;
    }

    /** Área de arremesso para o A7: faixa plana e seca de 5 × 27, com cerca de 24 blocos livres à frente. */
    private Vec3 prepareRange(ServerLevel level, int x, int z) {
        BlockPos center = findSite(level, x, z - 12, 2, 13);
        int groundY = flattenArea(level, center.getX(), center.getZ(), 2, 13);
        return Vec3.atBottomCenterOf(new BlockPos(center.getX(), groundY + 1, center.getZ() + 12));
    }

    /** Primeiro ponto (em espiral a partir de x, z) onde cabe uma área seca com chão firme. */
    private BlockPos findSite(ServerLevel level, int x, int z, int halfX, int halfZ) {
        StringBuilder reasons = new StringBuilder();
        for (int radius = 0; radius <= 128; radius += 8) {
            List<int[]> candidates = new ArrayList<>();
            if (radius == 0) {
                candidates.add(new int[]{0, 0});
            } else {
                for (int i = -radius; i <= radius; i += 8) {
                    candidates.add(new int[]{i, -radius});
                    candidates.add(new int[]{i, radius});
                    if (i != -radius && i != radius) {
                        candidates.add(new int[]{-radius, i});
                        candidates.add(new int[]{radius, i});
                    }
                }
            }
            for (int[] offset : candidates) {
                String problem = areaProblem(level, x + offset[0], z + offset[1], halfX, halfZ);
                if (problem == null) {
                    return new BlockPos(x + offset[0], 0, z + offset[1]);
                }
                if (reasons.length() < 500) {
                    reasons.append(" (").append(x + offset[0]).append(",").append(z + offset[1]).append("): ").append(problem).append(';');
                }
            }
        }
        throw new IllegalStateException("nenhuma area de terra firme e seca encontrada perto de (" + x + ", " + z + "): " + reasons);
    }

    /** Por que a área não serve, ou {@code null} se serve: precisa de chão cheio e nenhum fluido por perto. */
    private static String areaProblem(ServerLevel level, int cx, int cz, int halfX, int halfZ) {
        for (int dx = -halfX - 1; dx <= halfX + 1; dx++) {
            for (int dz = -halfZ - 1; dz <= halfZ + 1; dz++) {
                level.getChunk((cx + dx) >> 4, (cz + dz) >> 4);
            }
        }
        int groundY = groundLevel(level, cx, cz);
        if (groundY == Integer.MIN_VALUE) {
            return "sem bloco cheio no topo da coluna central";
        }
        for (int dx = -halfX - 1; dx <= halfX + 1; dx++) {
            for (int dz = -halfZ - 1; dz <= halfZ + 1; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    BlockPos pos = new BlockPos(cx + dx, groundY + dy, cz + dz);
                    if (!level.getFluidState(pos).isEmpty()) {
                        return "fluido em " + pos;
                    }
                }
            }
        }
        return null;
    }

    /** O y do bloco cheio mais alto da coluna central, até 4 blocos abaixo da superfície. */
    private static int groundLevel(ServerLevel level, int cx, int cz) {
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
        int groundY = top - 1;
        while (groundY > top - 5 && !isFullBlock(level, new BlockPos(cx, groundY, cz))) {
            groundY--;
        }
        return isFullBlock(level, new BlockPos(cx, groundY, cz)) ? groundY : Integer.MIN_VALUE;
    }

    /** Nivela a área no nível do chão do centro: chão cheio embaixo e quatro blocos livres acima. */
    private static int flattenArea(ServerLevel level, int cx, int cz, int halfX, int halfZ) {
        int groundY = groundLevel(level, cx, cz);
        for (int dx = -halfX; dx <= halfX; dx++) {
            for (int dz = -halfZ; dz <= halfZ; dz++) {
                BlockPos floorPos = new BlockPos(cx + dx, groundY, cz + dz);
                if (!isFullBlock(level, floorPos)) {
                    level.setBlock(floorPos, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                }
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos above = floorPos.above(dy);
                    if (!level.getBlockState(above).isAir()) {
                        level.setBlock(above, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        return groundY;
    }

    private static boolean isFullBlock(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }

    /** Ponto onde os pés ficam a (dx, dz) blocos da fogueira, no nível dela. */
    private Vec3 standingSpot(ServerLevel level, BlockPos campfire, int dx, int dz) {
        BlockPos feet = campfire.offset(dx, 0, dz);
        level.getChunk(feet.getX() >> 4, feet.getZ() >> 4);
        for (int i = 0; i < 4; i++) {
            if (isFullBlock(level, feet.below())
                    && level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                    && level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty()
                    && level.getFluidState(feet).isEmpty()) {
                return Vec3.atBottomCenterOf(feet);
            }
            feet = feet.above();
        }
        throw new IllegalStateException("sem ponto de apoio perto de " + campfire);
    }

    private void saveState() throws IOException {
        Properties state = new Properties();
        state.setProperty("inventoryA", expectedA);
        state.setProperty("posA", savedPosA.x + "," + savedPosA.y + "," + savedPosA.z);
        state.setProperty("marker", marker.getX() + "," + marker.getY() + "," + marker.getZ());
        state.setProperty("f1", f1.getX() + "," + f1.getY() + "," + f1.getZ());
        state.setProperty("floor", shelterFloor.getX() + "," + shelterFloor.getY() + "," + shelterFloor.getZ());
        state.setProperty("fingerprint", Integer.toString(fingerprint));
        Files.createDirectories(stateFile.getParent());
        try (OutputStream out = Files.newOutputStream(stateFile)) {
            state.store(out, "estado da fase 1 (cenario M1-T1)");
        }
    }

    private void loadState() throws IOException {
        Properties state = new Properties();
        try (InputStream in = Files.newInputStream(stateFile)) {
            state.load(in);
        }
        expectedA = state.getProperty("inventoryA");
        savedPosA = parseVec(state.getProperty("posA"));
        marker = parsePos(state.getProperty("marker"));
        f1 = parsePos(state.getProperty("f1"));
        shelterFloor = parsePos(state.getProperty("floor"));
        fingerprint = Integer.parseInt(state.getProperty("fingerprint"));
        s.require(expectedA != null && !expectedA.isEmpty(), "inventario esperado de A ausente no estado");
    }

    private static Vec3 parseVec(String text) {
        String[] parts = text.split(",");
        return new Vec3(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
    }

    private static BlockPos parsePos(String text) {
        String[] parts = text.split(",");
        return new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }
}
