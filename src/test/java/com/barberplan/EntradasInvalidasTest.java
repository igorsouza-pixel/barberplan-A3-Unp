package com.barberplan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.barberplan.agendamento.Agendamento;
import com.barberplan.agendamento.AgendamentoRepository;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Entradas estranhas ou adulteradas recebem uma recusa clara, nunca um erro interno. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({BancoEmbutidoConfig.class, RelogioParadoConfig.class})
@WithMockUser(roles = "BARBEIRO")
@Transactional
class EntradasInvalidasTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private AgendamentoRepository agendamentos;

    @Test
    void limpaCaracteresInvisiveisDoNomeEZerosDoTelefone() throws Exception {
        agendar(" Ana\u0000\n\u202e Maria ", "084 99999-0000").andExpect(status().is3xxRedirection());

        assertThat(agendamentos.findAll())
                .extracting(Agendamento::getNomeCliente, Agendamento::getTelefone)
                .containsExactly(tuple("Ana Maria", "84999990000"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"\u00a0", "\u200b", "\u0000"})
    void recusaNomeQuePareceVazio(String nome) throws Exception {
        agendar(nome, "84999990000").andExpect(model().attributeHasFieldErrors("form", "nome"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1e999999999", "1e3", "-1", "10,999", "30 reais", "1234567"})
    void recusaPrecoForaDoFormato(String preco) throws Exception {
        salvarServico(preco).andExpect(model().attributeHasFieldErrors("form", "preco"));
    }

    @Test
    void aceitaPrecoComCifraoEMostraComVirgula() throws Exception {
        salvarServico("R$ 30,50").andExpect(redirectedUrl("/barbeiro/servicos"));
        mvc.perform(get("/barbeiro/servicos/1")).andExpect(content().string(containsString("value=\"25,00\"")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"+999999999-12-31", "-999999999-01-01", "9999-12-31"})
    void agendaRecusaDatasExtremas(String data) throws Exception {
        mvc.perform(get("/barbeiro/agenda").param("data", data).param("visao", "SEMANA"))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource({"+999999999-12-31, ''", "2207-01-05, ''"})
    void bloqueioRecusaDatasDistantes(String inicio, String fim) throws Exception {
        mvc.perform(post("/barbeiro/datas-bloqueadas").with(csrf()).param("inicio", inicio).param("fim", fim))
                .andExpect(model().attributeHasFieldErrors("form", "inicio"));
    }

    @Test
    void removerBloqueioDeDataExtremaNaoFalha() throws Exception {
        mvc.perform(post("/barbeiro/datas-bloqueadas/{data}/remover", "+999999999-12-31").with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @ParameterizedTest
    @ValueSource(strings = {"dias[7].inicio1", "dias[-1].inicio1"})
    void horariosRecusamDiaInexistente(String campo) throws Exception {
        mvc.perform(post("/barbeiro/horarios").with(csrf()).param(campo, "08:00"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Verifique o endereço")));
    }

    @Test
    void servicoDesativadoDuranteOPreenchimentoVoltaParaAEscolha() throws Exception {
        mvc.perform(post("/agendar").with(csrf())
                        .param("servicoId", "999").param("data", "2027-01-05").param("horario", "09:00")
                        .param("nome", "Ana").param("telefone", "84999990000"))
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute("aviso", containsString("serviço não está mais disponível")));
    }

    @Test
    void confirmacaoDosDadosMostraOPreco() throws Exception {
        mvc.perform(get("/agendar").param("servicoId", "1").param("data", "2027-01-05").param("horario", "09:00"))
                .andExpect(content().string(containsString("R$ 25,00")));
    }

    @Test
    void enderecoCurtoLevaParaAAgenda() throws Exception {
        mvc.perform(get("/barbeiro")).andExpect(redirectedUrl("/barbeiro/agenda"));
    }

    private ResultActions agendar(String nome, String telefone) throws Exception {
        return mvc.perform(post("/agendar").with(csrf())
                .param("servicoId", "1").param("data", "2027-01-05").param("horario", "09:00")
                .param("nome", nome).param("telefone", telefone));
    }

    private ResultActions salvarServico(String preco) throws Exception {
        return mvc.perform(post("/barbeiro/servicos/novo").with(csrf())
                .param("nome", "Teste").param("preco", preco).param("duracaoMinutos", "30").param("ativo", "true"));
    }
}
