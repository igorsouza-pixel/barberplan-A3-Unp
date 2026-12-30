package com.barberplan.disponibilidade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.barberplan.BancoEmbutidoConfig;
import com.barberplan.RelogioParadoConfig;
import com.barberplan.agendamento.Agendamento;
import com.barberplan.agendamento.AgendamentoRepository;
import com.barberplan.servico.ServicoRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** O relógio está parado em segunda-feira, 04/01/2027, às 09:10. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({BancoEmbutidoConfig.class, RelogioParadoConfig.class})
@WithMockUser(roles = "BARBEIRO")
@Transactional
class ConfiguracaoControllerTest {

    private static final long CORTE = 1;
    private static final LocalDate TERCA = LocalDate.of(2027, 1, 5);

    @Autowired
    private MockMvc mvc;
    @Autowired
    private DisponibilidadeService disponibilidade;
    @Autowired
    private DataBloqueadaRepository datasBloqueadas;
    @Autowired
    private PeriodoAtendimentoRepository periodos;
    @Autowired
    private AgendamentoRepository agendamentos;
    @Autowired
    private ServicoRepository servicos;

    @Test
    void mostraOsHorariosAtuais() throws Exception {
        mvc.perform(get("/barbeiro/horarios"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("segunda-feira")))
                .andExpect(content().string(containsString("name=\"dias[0].inicio1\" value=\"08:00\"")))
                .andExpect(content().string(containsString("name=\"dias[0].fim2\" value=\"18:00\"")))
                .andExpect(content().string(containsString("name=\"dias[6].inicio1\" value=\"\"")));
    }

    @Test
    void substituiASemanaInteira() throws Exception {
        // Terça só à tarde (usando o segundo período) e domingo de manhã; os outros dias ficam fechados.
        mvc.perform(post("/barbeiro/horarios").with(csrf())
                        .param("dias[1].inicio2", "13:00").param("dias[1].fim2", "14:00")
                        .param("dias[6].inicio1", "08:00").param("dias[6].fim1", "09:00"))
                .andExpect(redirectedUrl("/barbeiro/horarios"));

        assertThat(disponibilidade.listarHorarios(CORTE, TERCA))
                .containsExactly(LocalTime.of(13, 0), LocalTime.of(13, 30));
        assertThat(disponibilidade.listarHorarios(CORTE, TERCA.plusDays(5))).hasSize(2);
        assertThat(disponibilidade.listarHorarios(CORTE, TERCA.plusDays(1))).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
        "08:00, '',    '',    ''",
        "12:00, 08:00, '',    ''",
        "08:00, 08:00, '',    ''",
        "08:00, 12:00, 11:00, 18:00",
        "8h,    12:00, '',    ''"
    })
    void recusaPeriodosIncorretosSemAlterarNada(String inicio1, String fim1, String inicio2, String fim2)
            throws Exception {
        mvc.perform(post("/barbeiro/horarios").with(csrf())
                        .param("dias[0].inicio1", inicio1).param("dias[0].fim1", fim1)
                        .param("dias[0].inicio2", inicio2).param("dias[0].fim2", fim2))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "dias[0].inicio1"))
                .andExpect(content().string(containsString("class=\"erro\"")))
                .andExpect(content().string(not(containsString("Failed to convert"))));
        assertThat(periodos.count()).isEqualTo(12);
    }

    @Test
    void bloqueiaUmIntervaloEDepoisLiberaUmDia() throws Exception {
        mvc.perform(post("/barbeiro/datas-bloqueadas").with(csrf())
                        .param("inicio", "2027-01-05").param("fim", "2027-01-07").param("motivo", "Férias"))
                .andExpect(redirectedUrl("/barbeiro/datas-bloqueadas"));
        assertThat(datasBloqueadas.count()).isEqualTo(3);
        assertThat(disponibilidade.listarHorarios(CORTE, TERCA)).isEmpty();
        mvc.perform(get("/barbeiro/datas-bloqueadas"))
                .andExpect(content().string(containsString("05/01/2027")))
                .andExpect(content().string(containsString("Férias")));

        mvc.perform(post("/barbeiro/datas-bloqueadas/2027-01-05/remover").with(csrf()))
                .andExpect(redirectedUrl("/barbeiro/datas-bloqueadas"));
        assertThat(disponibilidade.listarHorarios(CORTE, TERCA)).isNotEmpty();
    }

    @Test
    void bloquearDeNovoTrocaOMotivo() throws Exception {
        for (String motivo : new String[] {"Folga", "Feriado"}) {
            mvc.perform(post("/barbeiro/datas-bloqueadas").with(csrf())
                    .param("inicio", "2027-01-05").param("fim", "").param("motivo", motivo))
                    .andExpect(status().is3xxRedirection());
        }
        assertThat(datasBloqueadas.findAll()).singleElement()
                .extracting(DataBloqueada::getMotivo).isEqualTo("Feriado");
    }

    @ParameterizedTest
    @CsvSource({
        "'',         '',         inicio",
        "2027-02-31, '',         inicio",
        "2027-01-03, '',         inicio",
        "2027-01-05, 2027-01-04, fim",
        "2027-01-05, 2028-01-06, fim"
    })
    void recusaBloqueiosIncorretos(String inicio, String fim, String campoComErro) throws Exception {
        mvc.perform(post("/barbeiro/datas-bloqueadas").with(csrf()).param("inicio", inicio).param("fim", fim))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", campoComErro));
        assertThat(datasBloqueadas.count()).isZero();
    }

    @Test
    void avisaSobreAgendamentosQueFicaramForaSemCancelar() throws Exception {
        Agendamento agendamento = agendamentos.saveAndFlush(new Agendamento(
                servicos.findById(CORTE).orElseThrow(), "Ana Lima", "84999990000",
                LocalDateTime.parse("2027-01-05T17:30"), Instant.now()));
        mvc.perform(get("/barbeiro/horarios")).andExpect(content().string(not(containsString("Ana Lima"))));

        // Terça passa a fechar às 17:45, antes do fim do atendimento da Ana (18:00).
        mvc.perform(post("/barbeiro/horarios").with(csrf())
                .param("dias[1].inicio1", "08:00").param("dias[1].fim1", "17:45"));

        mvc.perform(get("/barbeiro/horarios"))
                .andExpect(content().string(containsString("Agendamentos fora do atendimento")))
                .andExpect(content().string(containsString("05/01/2027 17:30 - Ana Lima")));
        assertThat(agendamentos.findById(agendamento.getId()).orElseThrow().isAtivo()).isTrue();
    }

    @Test
    void dadosGeraisMudamAPaginaPublica() throws Exception {
        mvc.perform(post("/barbeiro/configuracoes").with(csrf())
                        .param("nomeBarbearia", "Barbearia do Zé").param("contato", "(84) 3222-0000")
                        .param("mesesDeRetencao", "6").param("intervaloMinutos", "60")
                        .param("antecedenciaMaximaDias", "7"))
                .andExpect(redirectedUrl("/barbeiro/configuracoes"));

        mvc.perform(get("/"))
                .andExpect(content().string(containsString("Barbearia do Zé")))
                .andExpect(content().string(containsString("max=\"2027-01-11\"")));
        mvc.perform(get("/privacidade").with(anonymous()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Barbearia do Zé")))
                .andExpect(content().string(containsString("(84) 3222-0000")))
                .andExpect(content().string(containsString("6 meses")));
        assertThat(disponibilidade.listarHorarios(CORTE, TERCA)).hasSize(8);
    }

    @Test
    void recusaDadosGeraisInvalidos() throws Exception {
        mvc.perform(post("/barbeiro/configuracoes").with(csrf())
                        .param("nomeBarbearia", " ").param("intervaloMinutos", "0").param("antecedenciaMaximaDias", "x"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors(
                        "form", "nomeBarbearia", "contato", "intervaloMinutos", "antecedenciaMaximaDias",
                        "mesesDeRetencao"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/barbeiro/servicos", "/barbeiro/horarios", "/barbeiro/datas-bloqueadas",
        "/barbeiro/configuracoes"})
    void visitanteNaoAcessaAsConfiguracoes(String endereco) throws Exception {
        mvc.perform(get(endereco).with(anonymous())).andExpect(status().is3xxRedirection());
        mvc.perform(post(endereco).with(anonymous()).with(csrf())).andExpect(status().is3xxRedirection());
        assertThat(periodos.count()).isEqualTo(12);
    }
}
