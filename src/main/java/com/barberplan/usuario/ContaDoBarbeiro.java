package com.barberplan.usuario;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ao iniciar, cria a conta única do barbeiro com o login e a senha das variáveis de ambiente.
 * Se a conta já existir, atualiza: é assim que se troca uma senha esquecida.
 */
@Component
public class ContaDoBarbeiro implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(ContaDoBarbeiro.class);
    private static final int TAMANHO_MINIMO = 10;
    /** O BCrypt não aceita senhas maiores. */
    private static final int MAXIMO_DE_BYTES = 72;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;
    private final String login;
    private final String senha;

    public ContaDoBarbeiro(
            UsuarioRepository usuarios,
            PasswordEncoder codificador,
            @Value("${barberplan.barbeiro.login}") String login,
            @Value("${barberplan.barbeiro.senha}") String senha) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.login = login.strip().toLowerCase(Locale.ROOT);
        this.senha = senha;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments argumentos) {
        if (login.isEmpty() && senha.isEmpty()) {
            if (usuarios.count() == 0) {
                LOG.warn("Nenhuma conta de barbeiro. Defina BARBERPLAN_BARBEIRO_LOGIN e BARBERPLAN_BARBEIRO_SENHA.");
            }
            return;
        }
        validar();

        usuarios.findAll().stream().findFirst().ifPresentOrElse(
                this::atualizar,
                () -> usuarios.save(new Usuario(login, codificador.encode(senha))));
    }

    private void atualizar(Usuario usuario) {
        if (!usuario.getLogin().equals(login) || !codificador.matches(senha, usuario.getSenhaHash())) {
            usuario.trocarCredenciais(login, codificador.encode(senha));
            LOG.info("Login e senha do barbeiro atualizados.");
        }
    }

    private void validar() {
        if (login.isEmpty() || login.length() > 60) {
            throw new IllegalStateException("BARBERPLAN_BARBEIRO_LOGIN deve ter de 1 a 60 caracteres.");
        }
        if (senha.length() < TAMANHO_MINIMO || senha.getBytes(StandardCharsets.UTF_8).length > MAXIMO_DE_BYTES) {
            throw new IllegalStateException("BARBERPLAN_BARBEIRO_SENHA deve ter de "
                    + TAMANHO_MINIMO + " a " + MAXIMO_DE_BYTES + " caracteres.");
        }
    }
}
