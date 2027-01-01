package com.barberplan.comum;

import java.net.InetAddress;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/**
 * Conta ações recentes de cada conexão de internet e recusa as que passam dos limites.
 * A contagem fica na memória: zera ao reiniciar e vale para uma única instância do sistema.
 */
public class ContadorPorConexao {

    /** No máximo {@code maximo} ações a cada {@code periodo}. */
    public record Limite(int maximo, Duration periodo) {
    }

    private static final Duration INTERVALO_DE_LIMPEZA = Duration.ofHours(1);

    private final Clock relogio;
    private final List<Limite> limites;
    private final Duration maiorPeriodo;
    private final Map<String, Deque<Instant>> acoesPorConexao = new HashMap<>();
    private Instant ultimaLimpeza = Instant.EPOCH;

    public ContadorPorConexao(Clock relogio, Limite... limites) {
        this.relogio = relogio;
        this.limites = List.of(limites);
        this.maiorPeriodo = this.limites.stream().map(Limite::periodo).max(Duration::compareTo).orElseThrow();
    }

    /** Registra a ação e devolve true, ou devolve false se a conexão atingiu um dos limites. */
    public synchronized boolean permitir(String enderecoIp) {
        Instant agora = relogio.instant();
        limparAntigos(agora);

        Deque<Instant> acoes = acoesPorConexao.computeIfAbsent(chave(enderecoIp), ip -> new ArrayDeque<>());
        removerExpiradas(acoes, agora);
        for (Limite limite : limites) {
            Instant inicio = agora.minus(limite.periodo());
            if (acoes.stream().filter(acao -> acao.isAfter(inicio)).count() >= limite.maximo()) {
                return false;
            }
        }
        acoes.addLast(agora);
        return true;
    }

    public synchronized void zerar(String enderecoIp) {
        acoesPorConexao.remove(chave(enderecoIp));
    }

    private void limparAntigos(Instant agora) {
        if (ultimaLimpeza.plus(INTERVALO_DE_LIMPEZA).isAfter(agora)) {
            return;
        }
        ultimaLimpeza = agora;
        acoesPorConexao.values().removeIf(acoes -> {
            removerExpiradas(acoes, agora);
            return acoes.isEmpty();
        });
    }

    private void removerExpiradas(Deque<Instant> acoes, Instant agora) {
        Instant limite = agora.minus(maiorPeriodo);
        while (!acoes.isEmpty() && !acoes.peekFirst().isAfter(limite)) {
            acoes.removeFirst();
        }
    }

    /** Uma casa com IPv6 recebe uma faixa enorme de endereços (/64), então a faixa conta como uma conexão. */
    private static String chave(String enderecoIp) {
        if (enderecoIp == null || enderecoIp.isBlank()) {
            throw new IllegalArgumentException("Endereço IP inválido");
        }

        byte[] bytes;
        try {
            bytes = InetAddress.ofLiteral(enderecoIp).getAddress();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Endereço IP inválido", e);
        }

        return HexFormat.of().formatHex(bytes.length == 16 ? Arrays.copyOf(bytes, 8) : bytes);
    }
}
