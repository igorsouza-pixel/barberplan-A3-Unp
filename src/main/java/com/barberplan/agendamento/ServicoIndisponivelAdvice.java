package com.barberplan.agendamento;

import com.barberplan.disponibilidade.DisponibilidadeController;
import com.barberplan.servico.ServicoNaoEncontradoException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * O barbeiro pode desativar um serviço enquanto um cliente preenche os dados. Nas páginas públicas, o cliente
 * volta para a escolha com uma explicação, em vez de ver "página não encontrada".
 */
@ControllerAdvice(assignableTypes = {AgendamentoController.class, DisponibilidadeController.class})
public class ServicoIndisponivelAdvice {

    @ExceptionHandler(ServicoNaoEncontradoException.class)
    String voltarParaAEscolha(RedirectAttributes redirect) {
        redirect.addFlashAttribute("aviso", "Esse serviço não está mais disponível. Escolha outro.");
        return "redirect:/";
    }
}
