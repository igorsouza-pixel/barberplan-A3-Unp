package com.barberplan.usuario;

import com.barberplan.disponibilidade.DisponibilidadeService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Só mostra a página. O envio (POST /entrar) é tratado pelo Spring Security. */
@Controller
public class LoginController {

    private final DisponibilidadeService disponibilidade;

    public LoginController(DisponibilidadeService disponibilidade) {
        this.disponibilidade = disponibilidade;
    }

    @GetMapping("/entrar")
    public String entrar(Principal barbeiro, Model model) {
        if (barbeiro != null) {
            return "redirect:/barbeiro/agenda";
        }
        model.addAttribute("nomeBarbearia", disponibilidade.nomeDaBarbearia());
        return "entrar";
    }
}
