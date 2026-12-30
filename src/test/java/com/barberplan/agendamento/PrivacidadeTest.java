package com.barberplan.agendamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.barberplan.BancoEmbutidoConfig;
import com.barberplan.RelogioParadoConfig;
import com.barberplan.servico.ServicoRepository;
import java.time.Instant;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** O relógio está parado em 04/01/2027, às 09:10, e a retenção inicial é de 12 meses. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({BancoEmbutidoConfig.class, RelogioParadoConfig.class})
@WithMockUser(roles = "BARBEIRO")
@Transactional
class PrivacidadeTest {

    private static final String ANA = "84999990000";
    private static final String BIA = "84988880000";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private PrivacidadeService privacidade;
    @Autowired
    private AgendamentoRepository agendamentos;
    @Autowired
    private ServicoRepository servicos;

    @Test
    void excluiSomenteOsMaisAntigosQueOPrazo() {
        salvar(ANA, "2026-01-03T10:00");
        salvar(ANA, "2026-01-05T10:00");
        salvar(ANA, "2027-01-05T10:00");

        assertThat(privacidade.excluirAntigos()).isEqualTo(1);
        assertThat(agendamentos.count()).isEqualTo(2);
    }

    @Test
    void excluiOsDadosDeUmClienteSemPerderAgendamentosFuturos() throws Exception {
        salvar(ANA, "2027-01-04T08:00");
        salvar(ANA, "2027-01-05T10:00");
        salvar(ANA, "2027-01-05T11:00").cancelar(LocalDateTime.parse("2027-01-04T09:00"));
        salvar(BIA, "2027-01-04T08:30");
        agendamentos.flush();

        mvc.perform(post("/barbeiro/clientes/excluir").with(csrf()).param("telefone", "(84) 99999-0000"))
                .andExpect(redirectedUrl("/barbeiro/configuracoes"))
                .andExpect(flash().attribute("aviso", containsString("Registros excluídos: 2.")))
                .andExpect(flash().attribute("aviso", containsString("futuros mantidos: 1")));

        assertThat(agendamentos.countByTelefone(ANA)).isEqualTo(1);
        assertThat(agendamentos.countByTelefone(BIA)).isEqualTo(1);
    }

    @Test
    void telefoneInvalidoOuVisitanteNaoExcluemNada() throws Exception {
        salvar(ANA, "2027-01-04T08:00");

        mvc.perform(post("/barbeiro/clientes/excluir").with(csrf()).param("telefone", "123"))
                .andExpect(flash().attribute("aviso", containsString("Nada foi excluído")));
        mvc.perform(post("/barbeiro/clientes/excluir").with(csrf()).with(anonymous()).param("telefone", ANA))
                .andExpect(status().is3xxRedirection());

        assertThat(agendamentos.count()).isEqualTo(1);
    }

    private Agendamento salvar(String telefone, String inicio) {
        return agendamentos.saveAndFlush(new Agendamento(
                servicos.findById(1L).orElseThrow(), "Cliente", telefone, LocalDateTime.parse(inicio), Instant.now()));
    }
}
