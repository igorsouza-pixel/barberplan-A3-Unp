package com.barberplan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** Muitos clientes consultando horários juntos, com página e banco reais, mas sem passar pela rede. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({BancoEmbutidoConfig.class, RelogioParadoConfig.class})
class CargaTest {

    private static final int CONSULTAS = 1000;
    private static final int AO_MESMO_TEMPO = 50;

    @Autowired
    private MockMvc mvc;

    @Test
    void atendeMuitasConsultasSimultaneas() throws Exception {
        LocalDate dia = LocalDate.of(2027, 1, 5);
        List<Callable<Integer>> consultas = new ArrayList<>();
        for (int i = 0; i < CONSULTAS; i++) {
            String data = dia.plusDays(i % 20).toString();
            consultas.add(() -> mvc.perform(get("/").param("servicoId", "1").param("data", data))
                    .andReturn().getResponse().getStatus());
        }

        Instant inicio = Instant.now();
        try (var clientes = Executors.newFixedThreadPool(AO_MESMO_TEMPO)) {
            for (Future<Integer> resposta : clientes.invokeAll(consultas)) {
                assertThat(resposta.get()).isEqualTo(200);
            }
        }
        Duration duracao = Duration.between(inicio, Instant.now());
        LoggerFactory.getLogger(CargaTest.class).info("{} consultas em {} ms", CONSULTAS, duracao.toMillis());
        // Folga grande de propósito: o teste procura travamentos, não mede a velocidade do computador.
        assertThat(duracao).isLessThan(Duration.ofSeconds(60));
    }
}
