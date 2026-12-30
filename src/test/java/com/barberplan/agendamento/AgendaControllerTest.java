package com.barberplan.agendamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.barberplan.BancoEmbutidoConfig;
import com.barberplan.RelogioParadoConfig;
import com.barberplan.servico.ServicoRepository;
import java.time.Instant;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** O relógio está parado em segunda-feira, 04/01/2027, às 09:10. */
@SpringBootTest(properties = "barberplan.limite-de-envios.por-dez-minutos=1")
@AutoConfigureMockMvc
@Import({BancoEmbutidoConfig.class, RelogioParadoConfig.class})
@WithMockUser(roles = "BARBEIRO")
class AgendaControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private AgendamentoRepository agendamentos;
    @Autowired
    private ServicoRepository servicos;

    @AfterEach
    void limpar() {
        agendamentos.deleteAll();
    }

    @Test
    void agendaDoDiaMostraHojeComOsDadosDosClientes() throws Exception {
        salvar("Ana Lima", "2027-01-04T10:00");
        salvar("Bia Reis", "2027-01-05T10:00");

        mvc.perform(get("/barbeiro/agenda"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ana Lima")))
                .andExpect(content().string(containsString("(84) 99999-0000")))
                .andExpect(content().string(containsString("10:00 às 10:30")))
                .andExpect(content().string(containsString("1 agendamento<")))
                .andExpect(content().string(not(containsString("Bia Reis"))));
    }

    @Test
    void agendaDaSemanaVaiDeSegundaADomingo() throws Exception {
        salvar("Domingo Anterior", "2027-01-03T10:00");
        salvar("Segunda", "2027-01-04T10:00");
        salvar("Domingo", "2027-01-10T10:00");
        salvar("Proxima Segunda", "2027-01-11T10:00");

        mvc.perform(get("/barbeiro/agenda").param("visao", "SEMANA").param("data", "2027-01-07"))
                .andExpect(content().string(containsString(">Segunda<")))
                .andExpect(content().string(containsString(">Domingo<")))
                .andExpect(content().string(not(containsString("Domingo Anterior"))))
                .andExpect(content().string(not(containsString("Proxima Segunda"))));
    }

    @Test
    void cancelarLiberaOHorarioEMantemOHistorico() throws Exception {
        Agendamento agendamento = salvar("Ana Lima", "2027-01-05T10:00");

        mvc.perform(cancelamento(agendamento))
                .andExpect(redirectedUrl("/barbeiro/agenda?visao=DIA&data=2027-01-05"))
                .andExpect(flash().attributeExists("aviso"));

        assertThat(statusDe(agendamento)).isEqualTo(StatusAgendamento.CANCELADO);
        mvc.perform(get("/barbeiro/agenda").param("data", "2027-01-05"))
                .andExpect(content().string(containsString("Ana Lima")))
                .andExpect(content().string(containsString("Sem agendamentos")))
                .andExpect(content().string(not(containsString("Confirmar cancelamento"))));
        mvc.perform(get("/").param("servicoId", "1").param("data", "2027-01-05"))
                .andExpect(content().string(containsString(">10:00</a>")));
        mvc.perform(get("/agendamentos/{id}", agendamento.getId()))
                .andExpect(content().string(containsString("Agendamento cancelado")));
    }

    @Test
    void naoCancelaAtendimentoQueJaTerminou() throws Exception {
        Agendamento passado = salvar("Ana Lima", "2027-01-04T08:00");
        Agendamento emAndamento = salvar("Bia Reis", "2027-01-04T09:00");

        mvc.perform(cancelamento(passado)).andExpect(status().is3xxRedirection());
        mvc.perform(cancelamento(emAndamento)).andExpect(status().is3xxRedirection());

        assertThat(statusDe(passado)).isEqualTo(StatusAgendamento.AGENDADO);
        assertThat(statusDe(emAndamento)).isEqualTo(StatusAgendamento.CANCELADO);
    }

    @Test
    void visitanteNaoCancela() throws Exception {
        Agendamento agendamento = salvar("Ana Lima", "2027-01-05T10:00");

        mvc.perform(cancelamento(agendamento).with(anonymous())).andExpect(status().is3xxRedirection());

        assertThat(statusDe(agendamento)).isEqualTo(StatusAgendamento.AGENDADO);
    }

    @Test
    void limiteContraSpamNaoSeAplicaAoBarbeiro() throws Exception {
        for (String horario : new String[] {"14:00", "14:30", "15:00"}) {
            mvc.perform(post("/agendar").with(csrf())
                            .param("servicoId", "1").param("data", "2027-01-05").param("horario", horario)
                            .param("nome", "Ana Lima").param("telefone", "84999990000"))
                    .andExpect(status().is3xxRedirection());
        }
        assertThat(agendamentos.count()).isEqualTo(3);
    }

    @Test
    void agendamentoInexistenteRetorna404() throws Exception {
        mvc.perform(post("/barbeiro/agendamentos/00000000-0000-0000-0000-000000000000/cancelar").with(csrf())
                        .param("visao", "DIA").param("data", "2027-01-05"))
                .andExpect(status().isNotFound());
    }

    private Agendamento salvar(String nome, String inicio) {
        return agendamentos.save(new Agendamento(servicos.findById(1L).orElseThrow(), nome, "84999990000",
                LocalDateTime.parse(inicio), Instant.now()));
    }

    private StatusAgendamento statusDe(Agendamento agendamento) {
        return agendamentos.findById(agendamento.getId()).orElseThrow().getStatus();
    }

    private static MockHttpServletRequestBuilder cancelamento(Agendamento agendamento) {
        return post("/barbeiro/agendamentos/{id}/cancelar", agendamento.getId()).with(csrf())
                .param("visao", "DIA").param("data", "2027-01-05");
    }
}
