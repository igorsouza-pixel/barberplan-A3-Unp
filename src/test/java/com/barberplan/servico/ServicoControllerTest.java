package com.barberplan.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.LocalDateTime;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import({BancoEmbutidoConfig.class, RelogioParadoConfig.class})
@WithMockUser(roles = "BARBEIRO")
@Transactional
class ServicoControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ServicoRepository servicos;
    @Autowired
    private AgendamentoRepository agendamentos;
    @Autowired
    private EntityManager banco;

    @Test
    void criaServicoQueOClientePassaAVer() throws Exception {
        mvc.perform(get("/barbeiro/servicos/novo"))
                .andExpect(content().string(containsString("action=\"/barbeiro/servicos/novo\"")));
        mvc.perform(envio("/barbeiro/servicos/novo", " Sobrancelha ", "15,50", "20", true))
                .andExpect(redirectedUrl("/barbeiro/servicos"));

        mvc.perform(get("/"))
                .andExpect(content().string(containsString("Sobrancelha")))
                .andExpect(content().string(containsString("R$ 15,50")))
                .andExpect(content().string(containsString("20 min")));
    }

    @Test
    void mudarADuracaoNaoAlteraAgendamentosJaFeitos() throws Exception {
        Servico corte = servicos.findById(1L).orElseThrow();
        Agendamento agendamento = agendamentos.save(new Agendamento(
                corte, "Ana", "84999990000", LocalDateTime.parse("2027-01-05T09:00"), Instant.now()));

        mvc.perform(get("/barbeiro/servicos/1"))
                .andExpect(content().string(containsString("action=\"/barbeiro/servicos/1\"")))
                .andExpect(content().string(containsString("value=\"25,00\"")));
        mvc.perform(envio("/barbeiro/servicos/1", "Corte", "30,00", "45", true))
                .andExpect(redirectedUrl("/barbeiro/servicos"));
        banco.flush();
        banco.clear();

        assertThat(servicos.findById(1L).orElseThrow().getDuracaoMinutos()).isEqualTo(45);
        assertThat(agendamentos.findById(agendamento.getId()).orElseThrow().getFim())
                .isEqualTo(LocalDateTime.parse("2027-01-05T09:30"));
    }

    @Test
    void servicoInativoSomeParaOClienteMasPodeSerReativado() throws Exception {
        mvc.perform(envio("/barbeiro/servicos/2", "Barba", "20,00", "30", false))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get("/")).andExpect(content().string(not(containsString(">Barba<"))));
        mvc.perform(get("/").param("servicoId", "2").param("data", "2027-01-05"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/barbeiro/servicos/2")).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"25,00", "25.00", "25"})
    void entendeVirgulaOuPontoNosCentavos(String preco) throws Exception {
        mvc.perform(envio("/barbeiro/servicos/novo", "Novo", preco, "30", true))
                .andExpect(status().is3xxRedirection());

        assertThat(servicos.findByNomeIgnoreCase("novo").orElseThrow().getPreco()).isEqualByComparingTo("25");
    }

    @ParameterizedTest
    @CsvSource({
        "'',      '25,00', 30,  nome",
        "corte,   '25,00', 30,  nome",
        "Novo,    1.500,   30,  preco",
        "Novo,    '1.500,00', 30, preco",
        "Novo,    '-1,00', 30,  preco",
        "Novo,    '1,999', 30,  preco",
        "Novo,    abc,     30,  preco",
        "Novo,    '25,00', 4,   duracaoMinutos",
        "Novo,    '25,00', 481, duracaoMinutos",
        "Novo,    '25,00', x,   duracaoMinutos"
    })
    void recusaDadosInvalidos(String nome, String preco, String duracao, String campoComErro) throws Exception {
        long antes = servicos.count();

        mvc.perform(envio("/barbeiro/servicos/novo", nome, preco, duracao, true))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", campoComErro))
                .andExpect(content().string(not(containsString("Failed to convert"))));
        assertThat(servicos.count()).isEqualTo(antes);
    }

    private static MockHttpServletRequestBuilder envio(
            String endereco, String nome, String preco, String duracao, boolean ativo) {
        MockHttpServletRequestBuilder requisicao = post(endereco).with(csrf())
                .param("nome", nome).param("preco", preco).param("duracaoMinutos", duracao).param("_ativo", "on");
        return ativo ? requisicao.param("ativo", "true") : requisicao;
    }
}
