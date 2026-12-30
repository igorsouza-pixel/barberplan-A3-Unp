package com.barberplan.agendamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.barberplan.BancoEmbutidoConfig;
import com.barberplan.RelogioParadoConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest(properties = "BARBERPLAN_ENVIOS_POR_DEZ_MINUTOS=2")
@AutoConfigureMockMvc
@Import({BancoEmbutidoConfig.class, RelogioParadoConfig.class})
class AgendamentoControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private AgendamentoRepository agendamentos;

    @AfterEach
    void limpar() {
        agendamentos.deleteAll();
    }

    @Test
    void clienteAgendaEVeAConfirmacaoSemDadosPessoais() throws Exception {
        String destino = mvc.perform(envio("10.0.0.1", "09:00"))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();

        assertThat(destino).startsWith("/agendamentos/");
        mvc.perform(get(destino))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Agendamento confirmado")))
                .andExpect(content().string(containsString("09:00 às 09:30")))
                .andExpect(content().string(not(containsString("Ana Lima"))))
                .andExpect(content().string(not(containsString("84999990000"))));
    }

    @Test
    void horarioOcupadoVoltaParaAEscolhaComAviso() throws Exception {
        mvc.perform(envio("10.0.0.2", "09:00")).andExpect(status().is3xxRedirection());

        mvc.perform(envio("10.0.0.3", "09:00"))
                .andExpect(redirectedUrl("/?servicoId=1&data=2027-01-05"))
                .andExpect(flash().attributeExists("aviso"));
        mvc.perform(get("/agendar").param("servicoId", "1").param("data", "2027-01-05").param("horario", "09:00"))
                .andExpect(redirectedUrl("/?servicoId=1&data=2027-01-05"));
        assertThat(agendamentos.count()).isEqualTo(1);
    }

    @Test
    void mostraOsErrosEMantemOQueFoiDigitado() throws Exception {
        mvc.perform(post("/agendar").with(csrf()).param("servicoId", "1").param("data", "2027-01-05").param("horario", "10:00")
                        .param("nome", " ").param("telefone", "123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Informe seu nome.")))
                .andExpect(content().string(containsString("Informe um telefone com DDD")))
                .andExpect(content().string(containsString("value=\"123\"")))
                .andExpect(content().string(containsString("value=\"10:00\"")))
                .andExpect(content().string(containsString("value=\"2027-01-05\"")));
    }

    @Test
    void roboQuePreencheAArmadilhaNaoAgenda() throws Exception {
        mvc.perform(envio("10.0.0.5", "09:00").param("assunto", "oferta"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Não foi possível confirmar")));
        assertThat(agendamentos.count()).isZero();
    }

    @Test
    void conexaoQueExageraRecebe429EAsOutrasContinuamAgendando() throws Exception {
        mvc.perform(envio("10.0.0.6", "09:00")).andExpect(status().is3xxRedirection());
        mvc.perform(envio("10.0.0.6", "09:30")).andExpect(status().is3xxRedirection());
        mvc.perform(envio("10.0.0.6", "10:00")).andExpect(status().isTooManyRequests());
        assertThat(agendamentos.count()).isEqualTo(2);

        mvc.perform(envio("10.0.0.7", "10:00")).andExpect(status().is3xxRedirection());
        assertThat(agendamentos.count()).isEqualTo(3);
    }

    @Test
    void respondeComErroDoClienteParaEnderecosInvalidos() throws Exception {
        mvc.perform(get("/agendar")).andExpect(status().isBadRequest());
        mvc.perform(post("/agendar").with(csrf()).param("data", "2027-02-31")).andExpect(status().isBadRequest());
        mvc.perform(get("/agendamentos/1")).andExpect(status().isBadRequest());
        mvc.perform(get("/agendamentos/00000000-0000-0000-0000-000000000000")).andExpect(status().isNotFound());
    }

    private static MockHttpServletRequestBuilder envio(String ip, String horario) {
        return post("/agendar").with(csrf())
                .with(requisicao -> {
                    requisicao.setRemoteAddr(ip);
                    return requisicao;
                })
                .param("servicoId", "1").param("data", "2027-01-05").param("horario", horario)
                .param("nome", "Ana Lima").param("telefone", "(84) 99999-0000");
    }
}
