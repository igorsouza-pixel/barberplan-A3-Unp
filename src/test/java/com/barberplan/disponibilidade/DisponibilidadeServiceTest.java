package com.barberplan.disponibilidade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.barberplan.BancoEmbutidoConfig;
import com.barberplan.agendamento.Agendamento;
import com.barberplan.agendamento.AgendamentoRepository;
import com.barberplan.servico.Servico;
import com.barberplan.servico.ServicoNaoEncontradoException;
import com.barberplan.servico.ServicoRepository;
import com.barberplan.servico.ServicoService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/** Usa o banco real com os dados das migrações e um relógio parado. Cada teste é desfeito no final. */
@SpringBootTest
@Import(BancoEmbutidoConfig.class)
@Transactional
class DisponibilidadeServiceTest {

    private static final LocalDate SEGUNDA = LocalDate.of(2027, 1, 4);
    /** 12:10 em UTC é 09:10 em Fortaleza. */
    private static final String SEGUNDA_09H10 = "2027-01-04T12:10:00Z";

    @Autowired
    private ServicoRepository servicos;
    @Autowired
    private ServicoService servicoService;
    @Autowired
    private PeriodoAtendimentoRepository periodos;
    @Autowired
    private DataBloqueadaRepository datasBloqueadas;
    @Autowired
    private ConfiguracaoRepository configuracoes;
    @Autowired
    private AgendamentoRepository agendamentos;

    @Test
    void ofereceManhaETardeEmDiaUtil() {
        assertThat(em(SEGUNDA_09H10).listarHorarios(idDe("Corte"), SEGUNDA.plusDays(1)))
                .hasSize(16)
                .startsWith(LocalTime.of(8, 0))
                .endsWith(LocalTime.of(17, 30))
                .doesNotContain(LocalTime.of(12, 0), LocalTime.of(13, 30));
    }

    @Test
    void servicoMaisLongoTemMenosHorarios() {
        assertThat(em(SEGUNDA_09H10).listarHorarios(idDe("Corte + Barba"), SEGUNDA.plusDays(1)))
                .hasSize(14)
                .contains(LocalTime.of(11, 0))
                .doesNotContain(LocalTime.of(11, 30))
                .endsWith(LocalTime.of(17, 0));
    }

    @Test
    void hojeNaoOfereceHorariosQueJaPassaram() {
        assertThat(em(SEGUNDA_09H10).listarHorarios(idDe("Corte"), SEGUNDA))
                .startsWith(LocalTime.of(9, 30));
    }

    @Test
    void naoOfereceHorariosNoDomingo() {
        assertThat(em(SEGUNDA_09H10).listarHorarios(idDe("Corte"), SEGUNDA.plusDays(6))).isEmpty();
    }

    @Test
    void naoOfereceHorariosEmDataBloqueada() {
        LocalDate feriado = SEGUNDA.plusDays(1);
        datasBloqueadas.save(new DataBloqueada(feriado, "Feriado"));

        assertThat(em(SEGUNDA_09H10).listarHorarios(idDe("Corte"), feriado)).isEmpty();
    }

    @Test
    void respeitaOsLimitesDaJanelaDeAgendamento() {
        DisponibilidadeService disponibilidade = em(SEGUNDA_09H10);

        // 2 de janeiro foi sábado; 3 e 4 de fevereiro são quarta e quinta: todos dias de atendimento.
        assertThat(disponibilidade.listarHorarios(idDe("Corte"), LocalDate.of(2027, 1, 2))).isEmpty();
        assertThat(disponibilidade.listarHorarios(idDe("Corte"), SEGUNDA.plusDays(30))).isNotEmpty();
        assertThat(disponibilidade.listarHorarios(idDe("Corte"), SEGUNDA.plusDays(31))).isEmpty();
    }

    @Test
    void retiraOsHorariosQueSobrepoemUmAgendamento() {
        LocalDate terca = SEGUNDA.plusDays(1);
        Servico corteEBarba = servicos.findById(idDe("Corte + Barba")).orElseThrow();
        agendamentos.save(new Agendamento(corteEBarba, "Ana", "84999990000", terca.atTime(9, 0), Instant.now()));

        // Ocupado das 09:00 às 10:00. Um serviço de 60 min também não cabe às 08:30.
        assertThat(em(SEGUNDA_09H10).listarHorarios(idDe("Corte"), terca))
                .startsWith(LocalTime.of(8, 0), LocalTime.of(8, 30), LocalTime.of(10, 0));
        assertThat(em(SEGUNDA_09H10).listarHorarios(idDe("Corte + Barba"), terca))
                .startsWith(LocalTime.of(8, 0), LocalTime.of(10, 0));
    }

    @Test
    void usaODiaDaBarbeariaENaoODoServidor() {
        // Em UTC já é terça, mas em Fortaleza ainda são 22:00 de segunda.
        assertThat(em("2027-01-05T01:00:00Z").janelaDeAgendamento().primeira()).isEqualTo(SEGUNDA);
    }

    @Test
    void recusaServicoInexistenteOuInativo() {
        Servico inativo = servicos.save(new Servico("Antigo", BigDecimal.TEN, 30, false));

        assertThatThrownBy(() -> em(SEGUNDA_09H10).listarHorarios(-1L, SEGUNDA))
                .isInstanceOf(ServicoNaoEncontradoException.class);
        assertThatThrownBy(() -> em(SEGUNDA_09H10).listarHorarios(inativo.getId(), SEGUNDA))
                .isInstanceOf(ServicoNaoEncontradoException.class);
    }

    private DisponibilidadeService em(String instante) {
        return new DisponibilidadeService(servicoService, periodos, datasBloqueadas, configuracoes, agendamentos,
                Clock.fixed(Instant.parse(instante), ZoneOffset.UTC));
    }

    private Long idDe(String nome) {
        return servicos.findByAtivoTrueOrderById().stream()
                .filter(servico -> servico.getNome().equals(nome))
                .findFirst().orElseThrow().getId();
    }
}
