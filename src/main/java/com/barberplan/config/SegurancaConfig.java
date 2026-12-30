package com.barberplan.config;

import com.barberplan.usuario.LimiteDeLoginFilter;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

/** Define o que é público e como o barbeiro entra. */
@Configuration
public class SegurancaConfig {

    @Bean
    SecurityFilterChain filtrosDeSeguranca(HttpSecurity http, Clock relogio) throws Exception {
        LimiteDeLoginFilter limiteDeLogin = new LimiteDeLoginFilter(relogio);
        SavedRequestAwareAuthenticationSuccessHandler irParaAgenda = new SavedRequestAwareAuthenticationSuccessHandler();
        irParaAgenda.setDefaultTargetUrl("/barbeiro/agenda");

        return http
                // Só o que está nesta lista é público. Uma página nova nasce protegida.
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers("/", "/agendar", "/agendamentos/*", "/privacidade", "/entrar").permitAll()
                        .requestMatchers("/css/**", "/img/**", "/error").permitAll()
                        .anyRequest().hasRole("BARBEIRO"))
                .formLogin(login -> login
                        .loginPage("/entrar")
                        .usernameParameter("login")
                        .passwordParameter("senha")
                        .successHandler((requisicao, resposta, autenticacao) -> {
                            limiteDeLogin.loginCorreto(requisicao);
                            irParaAgenda.onAuthenticationSuccess(requisicao, resposta, autenticacao);
                        })
                        .failureUrl("/entrar?erro"))
                .logout(logout -> logout
                        .logoutUrl("/sair")
                        .logoutSuccessUrl("/entrar?saiu"))
                .addFilterBefore(limiteDeLogin, UsernamePasswordAuthenticationFilter.class)
                // Em cookie, o código do formulário não expira com a sessão de quem demora para preencher.
                .csrf(csrf -> csrf.csrfTokenRepository(new CookieCsrfTokenRepository()))
                // O navegador só executa e carrega arquivos do próprio sistema.
                .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; form-action 'self'; frame-ancestors 'none'; base-uri 'none'")))
                .build();
    }

    @Bean
    PasswordEncoder codificadorDeSenhas() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
