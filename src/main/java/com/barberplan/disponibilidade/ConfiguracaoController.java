package com.barberplan.disponibilidade;

import com.barberplan.agendamento.Agendamento;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Páginas em que o barbeiro define horários, datas bloqueadas e dados gerais. */
@Controller
@RequestMapping("/barbeiro")
public class ConfiguracaoController {

    private static final int MAXIMO_DE_DIAS_POR_BLOQUEIO = 366;
    /** Evita bloquear 2207 por engano, em vez de 2027. */
    private static final int MAXIMO_DE_ANOS_A_FRENTE = 2;

    private final ConfiguracaoService configuracao;
    private final DisponibilidadeService disponibilidade;

    public ConfiguracaoController(ConfiguracaoService configuracao, DisponibilidadeService disponibilidade) {
        this.configuracao = configuracao;
        this.disponibilidade = disponibilidade;
    }

    @ModelAttribute("nomeBarbearia")
    String nomeBarbearia() {
        return disponibilidade.nomeDaBarbearia();
    }

    @ModelAttribute("foraDoAtendimento")
    List<Agendamento> foraDoAtendimento() {
        return configuracao.listarForaDoAtendimento();
    }

    /** A requisição citou um campo que não existe, como um oitavo dia da semana. */
    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    String campoInexistente(InvalidPropertyException e) {
        return "error";
    }

    @GetMapping("/horarios")
    public String horarios(Model model) {
        model.addAttribute("form", configuracao.lerHorarios());
        return "horarios-semana";
    }

    @PostMapping("/horarios")
    public String salvarHorarios(
            @ModelAttribute("form") HorariosForm form, BindingResult erros, RedirectAttributes redirect) {
        for (int i = 0; i < form.getDias().size(); i++) {
            String erro = form.getDias().get(i).erro();
            // Um horário que nem pôde ser lido já tem a própria mensagem.
            if (erro != null && !erros.hasFieldErrors("dias[" + i + "].*")) {
                erros.rejectValue("dias[" + i + "].inicio1", "periodo", erro);
            }
        }
        if (erros.hasErrors()) {
            return "horarios-semana";
        }
        configuracao.salvarHorarios(form);
        redirect.addFlashAttribute("aviso", "Horários salvos.");
        return "redirect:/barbeiro/horarios";
    }

    @GetMapping("/datas-bloqueadas")
    public String datasBloqueadas(@ModelAttribute("form") BloqueioForm form, Model model) {
        return mostrarDatasBloqueadas(model);
    }

    @PostMapping("/datas-bloqueadas")
    public String bloquear(
            @Valid @ModelAttribute("form") BloqueioForm form,
            BindingResult erros,
            Model model,
            RedirectAttributes redirect) {
        if (!erros.hasErrors()) {
            validarIntervalo(form, erros);
        }
        if (erros.hasErrors()) {
            return mostrarDatasBloqueadas(model);
        }
        configuracao.bloquear(form.getInicio(), form.ultimoDia(), form.getMotivo());
        redirect.addFlashAttribute("aviso", "Bloqueio salvo.");
        return "redirect:/barbeiro/datas-bloqueadas";
    }

    @PostMapping("/datas-bloqueadas/{data}/remover")
    public String desbloquear(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data, RedirectAttributes redirect) {
        configuracao.desbloquear(data);
        redirect.addFlashAttribute("aviso", "Bloqueio removido.");
        return "redirect:/barbeiro/datas-bloqueadas";
    }

    @GetMapping("/configuracoes")
    public String dadosGerais(Model model) {
        model.addAttribute("form", configuracao.lerDadosGerais());
        return "configuracoes";
    }

    @PostMapping("/configuracoes")
    public String salvarDadosGerais(
            @Valid @ModelAttribute("form") ConfiguracaoForm form, BindingResult erros, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            return "configuracoes";
        }
        configuracao.salvarDadosGerais(form);
        redirect.addFlashAttribute("aviso", "Dados gerais salvos.");
        return "redirect:/barbeiro/configuracoes";
    }

    private void validarIntervalo(BloqueioForm form, BindingResult erros) {
        LocalDate hoje = disponibilidade.agora().toLocalDate();
        if (form.getInicio().isBefore(hoje)) {
            erros.rejectValue("inicio", "passado", "Escolha uma data a partir de hoje.");
        } else if (form.getInicio().isAfter(hoje.plusYears(MAXIMO_DE_ANOS_A_FRENTE))) {
            erros.rejectValue("inicio", "distante", "Escolha uma data dos próximos dois anos.");
        } else if (form.ultimoDia().isBefore(form.getInicio())) {
            erros.rejectValue("fim", "ordem", "A data final precisa ser igual ou posterior à inicial.");
        } else if (!form.ultimoDia().isBefore(form.getInicio().plusDays(MAXIMO_DE_DIAS_POR_BLOQUEIO))) {
            erros.rejectValue("fim", "tamanho", "Bloqueie no máximo um ano por vez.");
        }
    }

    private String mostrarDatasBloqueadas(Model model) {
        model.addAttribute("datas", configuracao.listarDatasBloqueadas());
        return "datas-bloqueadas";
    }
}
