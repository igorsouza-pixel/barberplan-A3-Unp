package com.barberplan.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.barberplan.BancoEmbutidoConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {"barberplan.barbeiro.login=Carlos", "barberplan.barbeiro.senha=senha-de-teste"})
@AutoConfigureMockMvc
@Import(BancoEmbutidoConfig.class)
class LoginTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private PasswordEncoder codificador;

    @Test
    void guardaSomenteOHashDaSenha() {
        Usuario barbeiro = usuarios.findByLogin("carlos").orElseThrow();

        assertThat(barbeiro.getSenhaHash()).startsWith("{bcrypt}").doesNotContain("senha-de-teste");
    }

    @Test
    void agendaExigeLogin() throws Exception {
        mvc.perform(get("/barbeiro/agenda"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/entrar")));
        mvc.perform(get("/pagina-que-ainda-nao-existe"))
                .andExpect(header().string("Location", containsString("/entrar")));
    }

    @Test
    void entraEChegaNaAgenda() throws Exception {
        var sessao = (MockHttpSession) mvc.perform(login("10.1.0.1", " CARLOS ", "senha-de-teste"))
                .andExpect(authenticated().withRoles("BARBEIRO"))
                .andExpect(redirectedUrl("/barbeiro/agenda"))
                .andReturn().getRequest().getSession();

        mvc.perform(get("/barbeiro/agenda").session(sessao))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Agenda do dia")));
        mvc.perform(post("/sair").session(sessao).with(csrf()))
                .andExpect(redirectedUrl("/entrar?saiu"))
                .andExpect(unauthenticated());
    }

    @Test
    void recusaSenhaErradaELoginInexistenteComAMesmaResposta() throws Exception {
        mvc.perform(login("10.1.0.2", "carlos", "errada"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/entrar?erro"));
        mvc.perform(login("10.1.0.2", "ninguem", "errada"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/entrar?erro"));
    }

    @Test
    void bloqueiaAConexaoDepoisDeCincoErros() throws Exception {
        for (int i = 0; i < 5; i++) {
            mvc.perform(login("10.1.0.3", "carlos", "errada")).andExpect(redirectedUrl("/entrar?erro"));
        }

        mvc.perform(login("10.1.0.3", "carlos", "senha-de-teste"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/entrar?bloqueado"));
        mvc.perform(login("10.1.0.4", "carlos", "senha-de-teste")).andExpect(authenticated());
    }

    @Test
    void loginCorretoZeraAContagemDeErros() throws Exception {
        for (int rodada = 0; rodada < 2; rodada++) {
            for (int i = 0; i < 4; i++) {
                mvc.perform(login("10.1.0.5", "carlos", "errada")).andExpect(redirectedUrl("/entrar?erro"));
            }
            mvc.perform(login("10.1.0.5", "carlos", "senha-de-teste")).andExpect(authenticated());
        }
    }

    @Test
    void recusaEnviosForjadosPorOutrosSites() throws Exception {
        mvc.perform(post("/entrar").param("login", "carlos").param("senha", "senha-de-teste"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/barbeiro/agendamentos/00000000-0000-0000-0000-000000000000/cancelar")
                        .with(user("carlos").roles("BARBEIRO")))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void reiniciarComOutraSenhaTrocaASenhaSemCriarOutraConta() {
        new ContaDoBarbeiro(usuarios, codificador, "carlos", "outra-senha-boa").run(null);

        assertThat(usuarios.findAll()).singleElement().satisfies(barbeiro -> {
            assertThat(codificador.matches("outra-senha-boa", barbeiro.getSenhaHash())).isTrue();
            assertThat(codificador.matches("senha-de-teste", barbeiro.getSenhaHash())).isFalse();
        });
    }

    private static MockHttpServletRequestBuilder login(String ip, String login, String senha) {
        return post("/entrar").with(csrf())
                .with(requisicao -> {
                    requisicao.setRemoteAddr(ip);
                    return requisicao;
                })
                .param("login", login).param("senha", senha);
    }
}
