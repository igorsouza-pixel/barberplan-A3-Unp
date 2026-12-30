package com.barberplan.agendamento;

import com.barberplan.agendamento.Agenda.Visao;
import com.barberplan.disponibilidade.DisponibilidadeService;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Páginas do barbeiro. O acesso exige login, conforme SegurancaConfig. */
@Controller
@RequestMapping("/barbeiro")
public class AgendaController {

    private static final int PRIMEIRO_ANO = 2000;
    private static final int ULTIMO_ANO = 2100;

    private final AgendamentoService agendamentos;
    private final DisponibilidadeService disponibilidade;

    public AgendaController(AgendamentoService agendamentos, DisponibilidadeService disponibilidade) {
        this.agendamentos = agendamentos;
        this.disponibilidade = disponibilidade;
    }

    @GetMapping
    public String inicio() {
        return "redirect:/barbeiro/agenda";
    }

    @GetMapping("/agenda")
    public String agenda(
            @RequestParam(defaultValue = "DIA") Visao visao,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            Model model) {
        // Fora desta faixa, o banco e o cálculo da semana não conseguem representar a data.
        if (data != null && (data.getYear() < PRIMEIRO_ANO || data.getYear() > ULTIMO_ANO)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        model.addAttribute("nomeBarbearia", disponibilidade.nomeDaBarbearia());
        model.addAttribute("agenda", agendamentos.montarAgenda(visao, data));
        return "agenda";
    }

    @PostMapping("/agendamentos/{id}/cancelar")
    public String cancelar(
            @PathVariable UUID id,
            @RequestParam Visao visao,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            RedirectAttributes redirect) {
        try {
            agendamentos.cancelar(id);
            redirect.addFlashAttribute("aviso", "Agendamento cancelado. O horário está livre novamente.");
        } catch (AgendamentoEncerradoException e) {
            redirect.addFlashAttribute("aviso", "Esse atendimento já terminou e não pode ser cancelado.");
        }
        redirect.addAttribute("visao", visao.name());
        redirect.addAttribute("data", data.toString());
        return "redirect:/barbeiro/agenda";
    }
}
