package com.helheim.testharness;

import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Roteiro de passos executados tick a tick na thread do servidor. Cada verificação gera uma
 * linha PASS ou FAIL no relatório; a primeira falha encerra o cenário. No fim, o servidor é
 * desligado de forma limpa e o relatório fica em {@code hxt/phase-<n>-results.txt}.
 */
final class Script {
    /** @return detalhe a registrar, ou dispara {@link AssertionError} quando a verificação falha. */
    @FunctionalInterface
    interface Action {
        String run() throws Exception;
    }

    private enum Kind { DELAY, ACTION, WAIT }

    private static final class Entry {
        final Kind kind;
        final String id;
        final Action action;
        final BooleanSupplier condition;
        int remaining;

        Entry(Kind kind, String id, Action action, BooleanSupplier condition, int remaining) {
            this.kind = kind;
            this.id = id;
            this.action = action;
            this.condition = condition;
            this.remaining = remaining;
        }
    }

    private final MinecraftServer server;
    private final String phase;
    private final Deque<Entry> queue = new ArrayDeque<>();
    private final List<String> lines = new ArrayList<>();
    private final List<Runnable> observers = new ArrayList<>();
    private Runnable onShutdown = () -> {
    };
    private boolean stopped;
    private boolean failed;

    Script(MinecraftServer server, String phase) {
        this.server = server;
        this.phase = phase;
    }

    static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /** Ação executada antes de desligar o servidor (desligar os jogadores de teste, salvar). */
    void onShutdown(Runnable action) {
        onShutdown = action;
    }

    /** Passa a observar o roteiro a cada tick (diagnóstico de passos em andamento). */
    void observe(Runnable observer) {
        observers.add(observer);
    }

    void clearObservers() {
        observers.clear();
    }

    /** Espera alguns ticks antes do próximo passo. */
    void delay(int ticks) {
        queue.addLast(new Entry(Kind.DELAY, null, null, null, Math.max(1, ticks)));
    }

    /** Espera (sem bloquear o servidor) até a condição ser verdadeira. */
    void waitFor(String label, BooleanSupplier condition, int maxTicks) {
        queue.addLast(new Entry(Kind.WAIT, "aguardando " + label, null, condition, maxTicks));
    }

    /** Executa uma ação com verificação. O texto devolvido vai para o relatório. */
    void check(String id, Action action) {
        queue.addLast(new Entry(Kind.ACTION, id, action, null, 0));
    }

    /** Encerra o roteiro aqui mesmo (usado depois do último passo). */
    void end() {
        queue.addLast(new Entry(Kind.ACTION, "fim", () -> {
            finish(!failed);
            return null;
        }, null, 0));
    }

    void tick() {
        if (stopped) {
            return;
        }
        for (Runnable observer : observers) {
            observer.run();
        }
        Entry entry = queue.peekFirst();
        if (entry == null) {
            finish(false);
            return;
        }
        switch (entry.kind) {
            case DELAY -> {
                if (--entry.remaining <= 0) {
                    queue.pollFirst();
                }
            }
            case WAIT -> {
                if (entry.condition.getAsBoolean()) {
                    queue.pollFirst();
                } else if (--entry.remaining <= 0) {
                    fail(entry.id + ": tempo esgotado");
                }
            }
            case ACTION -> {
                queue.pollFirst();
                run(entry.id, entry.action);
            }
        }
    }

    private void run(String id, Action action) {
        try {
            String detail = action.run();
            if (!stopped) {
                pass(id, detail);
            }
        } catch (Throwable throwable) {
            HarnessMod.LOGGER.error("[HXT] passo {} falhou", id, throwable);
            fail(id + ": " + throwable.getMessage());
        }
    }

    private void pass(String id, String detail) {
        String line = "[PASS] " + id + (detail == null || detail.isEmpty() ? "" : " " + detail);
        lines.add(line);
        HarnessMod.LOGGER.info("[HXT] {}", line);
    }

    /** Encerra o cenário com uma falha, sem lançar exceção (para diagnósticos longos). */
    void fail(String id, String message) {
        fail(id + ": " + message);
    }

    private void fail(String message) {
        failed = true;
        String line = "[FAIL] " + message;
        lines.add(line);
        HarnessMod.LOGGER.error("[HXT] {}", line);
        finish(false);
    }

    private void finish(boolean ok) {
        if (stopped) {
            return;
        }
        stopped = true;
        lines.add("SCENARIO " + (ok ? "PASSED" : "FAILED"));
        try {
            onShutdown.run();
        } catch (Throwable throwable) {
            HarnessMod.LOGGER.error("[HXT] erro ao encerrar", throwable);
        }
        try {
            Path dir = server.getServerDirectory().resolve("hxt");
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("phase-" + phase + "-results.txt"), String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            HarnessMod.LOGGER.error("[HXT] nao foi possivel gravar o relatorio", e);
        }
        HarnessMod.LOGGER.info("[HXT] ===== fase {} encerrada: {} ({} verificacoes, {} falhas) =====",
                phase, ok ? "APROVADA" : "REPROVADA",
                lines.stream().filter(l -> l.startsWith("[PASS]")).count(),
                lines.stream().filter(l -> l.startsWith("[FAIL]")).count());
        server.halt(false);
    }
}
