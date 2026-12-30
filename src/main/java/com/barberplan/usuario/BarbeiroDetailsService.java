package com.barberplan.usuario;

import java.util.Locale;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Ensina o Spring Security a encontrar a conta. Quem compara a senha com o hash é o próprio Spring. */
@Service
public class BarbeiroDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    public BarbeiroDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String login) {
        return usuarios.findByLogin(login.strip().toLowerCase(Locale.ROOT))
                .map(usuario -> User.withUsername(usuario.getLogin())
                        .password(usuario.getSenhaHash())
                        .roles("BARBEIRO")
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Login não encontrado"));
    }
}
