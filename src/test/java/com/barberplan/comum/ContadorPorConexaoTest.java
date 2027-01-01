package com.barberplan.comum;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;


class ContadorPorConexaoTest {

    @Test
    void respeitaOLimiteMesmoComVinteTentativasSimultaneas() throws Exception {
        int tentativas = 20;
        int limiteMaximo = 5;

        ContadorPorConexao contador = new ContadorPorConexao(
                Clock.fixed(Instant.parse("2027-01-04T12:00:00Z"), java.time.ZoneOffset.UTC),
                new ContadorPorConexao.Limite(limiteMaximo, Duration.ofMinutes(15)));

        CyclicBarrier largada = new CyclicBarrier(tentativas);
        Callable<Boolean> tentar = () -> {
            largada.await();
            return contador.permitir("10.0.0.1");
        };

        try (var executor = Executors.newFixedThreadPool(tentativas)) {
            List<Future<Boolean>> resultados = new java.util.ArrayList<>();

            for (int i = 0; i < tentativas; i++) {
                resultados.add(executor.submit(tentar));
            }

            List<Boolean> permitidas = new java.util.ArrayList<>();
            for (Future<Boolean> resultado : resultados) {
                permitidas.add(resultado.get());
            }

            assertThat(permitidas).filteredOn(Boolean::booleanValue).hasSize(limiteMaximo);
            assertThat(permitidas).filteredOn(resultado -> !resultado).hasSize(tentativas - limiteMaximo);
        }
    }
    @Test
    void rejeitaEnderecoIpInvalido() {
        ContadorPorConexao contador = new ContadorPorConexao(
                Clock.systemUTC(),
                new ContadorPorConexao.Limite(5, Duration.ofMinutes(15)));

        assertThatThrownBy(() -> contador.permitir("endereco-invalido"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> contador.permitir(""))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> contador.permitir(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
