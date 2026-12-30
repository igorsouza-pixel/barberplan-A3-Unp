package com.barberplan.agendamento;

import com.barberplan.disponibilidade.DisponibilidadeService;
import com.barberplan.servico.ServicoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Páginas públicas em que o cliente confirma o agendamento. */
@Controller
public class AgendamentoController {

    private final AgendamentoService agendamentos;
    private final DisponibilidadeService disponibilidade;
    private final ServicoService servicos;
    private final LimiteDeEnvios limiteDeEnvios;

    public AgendamentoController(
            AgendamentoService agendamentos,
            DisponibilidadeService disponibilidade,
            ServicoService servicos,
            LimiteDeEnvios limiteDeEnvios) {
        this.agendamentos = agendamentos;
        this.disponibilidade = disponibilidade;
        this.servicos = servicos;
        this.limiteDeEnvios = limiteDeEnvios;
    }

    @GetMapping("/agendar")
    public String formulario(
            @ModelAttribute("form") AgendamentoForm form, BindingResult erros, Model model, RedirectAttributes redirect) {
        exigirHorarioInformado(form);
        if (!disponibilidade.estaDisponivel(form.getServicoId(), form.getData(), form.getHorario())) {
            return voltarAosHorarios(form, redirect);
        }
        return mostrarFormulario(form, model);
    }

    @PostMapping("/agendar")
    public String agendar(
            @Valid @ModelAttribute("form") AgendamentoForm form,
            BindingResult erros,
            Model model,
            RedirectAttributes redirect,
            HttpServletRequest requisicao,
            HttpServletResponse resposta) {
        exigirHorarioInformado(form);
        if (Telefone.normalizar(form.getTelefone()).isEmpty()) {
            erros.rejectValue("telefone", "invalido", "Informe um telefone com DDD, como (84) 99999-0000.");
        }
        if (form.getAssunto() != null && !form.getAssunto().isEmpty()) {
            erros.reject("armadilha", "Não foi possível confirmar. Tente novamente.");
        }
        if (erros.hasErrors()) {
            return mostrarFormulario(form, model);
        }
        // O barbeiro que entrou na conta pode marcar clientes à vontade.
        boolean barbeiro = requisicao.getUserPrincipal() != null;
        if (!barbeiro && !limiteDeEnvios.permitir(requisicao.getRemoteAddr())) {
            resposta.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            erros.reject("limite", "Muitos agendamentos foram enviados desta conexão. "
                    + "Aguarde alguns minutos ou fale com a barbearia.");
            return mostrarFormulario(form, model);
        }
        try {
            Agendamento agendamento = agendamentos.agendar(
                    form.getServicoId(), form.getData(), form.getHorario(), form.getNome(), form.getTelefone());
            // Redirecionar evita um segundo envio quando o cliente atualiza a página.
            return "redirect:/agendamentos/" + agendamento.getId();
        } catch (HorarioIndisponivelException e) {
            return voltarAosHorarios(form, redirect);
        }
    }

    @GetMapping("/agendamentos/{id}")
    public String confirmacao(@PathVariable UUID id, Model model) {
        model.addAttribute("nomeBarbearia", disponibilidade.nomeDaBarbearia());
        model.addAttribute("contato", disponibilidade.contatoDaBarbearia());
        model.addAttribute("agendamento", agendamentos.buscar(id));
        return "confirmacao";
    }

    /** Serviço, data e horário vêm do link, não de digitação: se faltarem, a requisição é inválida. */
    private static void exigirHorarioInformado(AgendamentoForm form) {
        if (form.getServicoId() == null || form.getData() == null || form.getHorario() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    private String mostrarFormulario(AgendamentoForm form, Model model) {
        model.addAttribute("nomeBarbearia", disponibilidade.nomeDaBarbearia());
        model.addAttribute("servico", servicos.buscarAtivo(form.getServicoId()));
        return "agendar";
    }

    private static String voltarAosHorarios(AgendamentoForm form, RedirectAttributes redirect) {
        redirect.addAttribute("servicoId", form.getServicoId());
        redirect.addAttribute("data", form.getData().toString());
        redirect.addFlashAttribute("aviso", "Esse horário não está mais disponível. Escolha outro.");
        return "redirect:/";
    }
}
