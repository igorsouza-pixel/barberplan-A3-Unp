package com.barberplan.agendamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.barberplan.BancoEmbutidoConfig;
import com.barberplan.RelogioParadoConfig;
import com.barberplan.servico.Servico;
import com.barberplan.servico.ServicoRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/** Sem @Transactional: a concorrência só é real se cada agendamento tiver a própria transação. */
@SpringBootTest
@Import({BancoEmbutidoConfig.class, RelogioParadoConfig.class})
class AgendamentoServiceTest {

    private static final long CORTE = 1;
    private static final long CORTE_E_BARBA = 3;
    private static final LocalDate TERCA = LocalDate.of(2027, 1, 5);

    @Autowired
    private AgendamentoService service;
    @Autowired
    private AgendamentoRepository agendamentos;
    @Autowired
    private ServicoRepository servicos;
    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void limpar() {
        agendamentos.deleteAll();
    }

    @Test
    void gravaOAgendamentoComFimETelefoneNormalizado() {
        Agendamento criado = service.agendar(CORTE_E_BARBA, TERCA, hora("09:00"), "  Ana Lima ", "(84) 99999-0000");

        Agendamento salvo = service.buscar(criado.getId());
        assertThat(salvo.getNomeCliente()).isEqualTo("Ana Lima");
        assertThat(salvo.getTelefone()).isEqualTo("84999990000");
        assertThat(salvo.getInicio()).isEqualTo(TERCA.atTime(9, 0));
        assertThat(salvo.getFim()).isEqualTo(TERCA.atTime(10, 0));
        assertThat(salvo.getStatus()).isEqualTo(StatusAgendamento.AGENDADO);
    }

    @Test
    void recusaSobreposicaoMasAceitaHorariosEncostados() {
        agendar(CORTE_E_BARBA, "09:00");

        assertThatThrownBy(() -> agendar(CORTE, "09:30")).isInstanceOf(HorarioIndisponivelException.class);
        assertThatThrownBy(() -> agendar(CORTE_E_BARBA, "08:30")).isInstanceOf(HorarioIndisponivelException.class);
        agendar(CORTE, "08:30");
        agendar(CORTE, "10:00");
        assertThat(agendamentos.count()).isEqualTo(3);
    }

    @Test
    void recusaHorariosQueAPaginaNaoOferece() {
        assertThatThrownBy(() -> agendar(CORTE, "12:30")).isInstanceOf(HorarioIndisponivelException.class);
        assertThatThrownBy(() -> agendar(CORTE, "09:07")).isInstanceOf(HorarioIndisponivelException.class);
        assertThatThrownBy(() -> service.agendar(CORTE, TERCA.minusDays(1), hora("09:00"), "Ana", "84999990000"))
                .as("já passou").isInstanceOf(HorarioIndisponivelException.class);
    }

    @Test
    void naoLimitaAgendamentosPorTelefone() {
        for (String horario : List.of("08:00", "08:30", "09:00", "09:30", "10:00")) {
            agendar(CORTE, horario);
        }
        assertThat(agendamentos.count()).isEqualTo(5);
    }

    @Test
    void cancelamentoLiberaOHorario() {
        Agendamento primeiro = agendar(CORTE, "09:00");
        jdbc.update("UPDATE agendamento SET status = 'CANCELADO' WHERE id = ?", primeiro.getId());

        assertThat(agendar(CORTE, "09:00").getId()).isNotEqualTo(primeiro.getId());
    }

    @Test
    void somenteUmClienteVenceQuandoVariosConfirmamJuntos() throws Exception {
        int clientes = 8;
        CyclicBarrier largada = new CyclicBarrier(clientes);
        Callable<Agendamento> confirmar = () -> {
            largada.await();
            return agendar(CORTE, "15:00");
        };

        List<Throwable> recusas = new ArrayList<>();
        try (var executor = Executors.newFixedThreadPool(clientes)) {
            List<Future<Agendamento>> resultados = new ArrayList<>();
            for (int i = 0; i < clientes; i++) {
                resultados.add(executor.submit(confirmar));
            }
            for (Future<Agendamento> resultado : resultados) {
                try {
                    resultado.get();
                } catch (ExecutionException e) {
                    recusas.add(e.getCause());
                }
            }
        }

        assertThat(recusas).hasSize(clientes - 1).allMatch(HorarioIndisponivelException.class::isInstance);
        assertThat(agendamentos.count()).isEqualTo(1);
    }

    @Test
    void oBancoRecusaConflitoMesmoSemPassarPeloService() {
        Servico corte = servicos.findById(CORTE).orElseThrow();
        agendamentos.saveAndFlush(new Agendamento(corte, "Ana", "84999990000", TERCA.atTime(9, 0), Instant.now()));

        assertThatThrownBy(() -> agendamentos.saveAndFlush(
                new Agendamento(corte, "Bia", "84988880000", TERCA.atTime(9, 15), Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("agendamento_sem_conflito");
    }

    private Agendamento agendar(long servicoId, String horario) {
        return service.agendar(servicoId, TERCA, hora(horario), "Ana", "84999990000");
    }

    private static LocalTime hora(String texto) {
        return LocalTime.parse(texto);
    }
}
