package com.barberplan.disponibilidade;

import com.barberplan.servico.ServicoService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Página pública de horários. Só traduz a requisição; as regras ficam no service. */
@Controller
public class DisponibilidadeController {

    private final DisponibilidadeService disponibilidade;
    private final ServicoService servicos;

    public DisponibilidadeController(DisponibilidadeService disponibilidade, ServicoService servicos) {
        this.disponibilidade = disponibilidade;
        this.servicos = servicos;
    }

    @GetMapping("/")
    public String horarios(
            @RequestParam(required = false) Long servicoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            Model model) {
        model.addAttribute("nomeBarbearia", disponibilidade.nomeDaBarbearia());
        model.addAttribute("servicos", servicos.listarAtivos());
        model.addAttribute("janela", disponibilidade.janelaDeAgendamento());
        model.addAttribute("servicoId", servicoId);
        model.addAttribute("data", data);
        if (servicoId != null && data != null) {
            model.addAttribute("horarios", disponibilidade.listarHorarios(servicoId, data));
        }
        return "horarios";
    }
}
