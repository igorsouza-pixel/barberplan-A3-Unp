package com.barberplan.usuario;

import com.barberplan.comum.ContadorPorConexao;
import com.barberplan.comum.ContadorPorConexao.Limite;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Dificulta a descoberta da senha por tentativa: 5 a cada 15 minutos por conexão.
 * Conta antes de conferir a senha, para que tentativas simultâneas não escapem do limite.
 */
public class LimiteDeLoginFilter extends OncePerRequestFilter {

    private static final RequestMatcher ENVIO_DO_LOGIN =
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/entrar");

    private final ContadorPorConexao contador;

    public LimiteDeLoginFilter(Clock relogio) {
        this.contador = new ContadorPorConexao(relogio, new Limite(5, Duration.ofMinutes(15)));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain proximos)
            throws ServletException, IOException {
        if (ENVIO_DO_LOGIN.matches(requisicao) && !contador.permitir(requisicao.getRemoteAddr())) {
            resposta.sendRedirect(requisicao.getContextPath() + "/entrar?bloqueado");
            return;
        }
        proximos.doFilter(requisicao, resposta);
    }

    /** Um login correto zera a contagem da conexão. */
    public void loginCorreto(HttpServletRequest requisicao) {
        contador.zerar(requisicao.getRemoteAddr());
    }
}
