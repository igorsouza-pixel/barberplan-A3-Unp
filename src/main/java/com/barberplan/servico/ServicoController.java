package com.barberplan.servico;

import com.barberplan.disponibilidade.DisponibilidadeService;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Páginas em que o barbeiro cadastra e edita os serviços. */
@Controller
@RequestMapping("/barbeiro/servicos")
public class ServicoController {

    private final ServicoService servicos;
    private final DisponibilidadeService disponibilidade;

    public ServicoController(ServicoService servicos, DisponibilidadeService disponibilidade) {
        this.servicos = servicos;
        this.disponibilidade = disponibilidade;
    }

    @InitBinder("form")
    void lerPreco(WebDataBinder binder) {
        binder.registerCustomEditor(BigDecimal.class, "preco", new PrecoEditor());
    }

    @ModelAttribute("nomeBarbearia")
    String nomeBarbearia() {
        return disponibilidade.nomeDaBarbearia();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("servicos", servicos.listarTodos());
        return "servicos";
    }

    @GetMapping("/novo")
    public String novo(@ModelAttribute("form") ServicoForm form) {
        return "servico";
    }

    @PostMapping("/novo")
    public String criar(
            @Valid @ModelAttribute("form") ServicoForm form, BindingResult erros, RedirectAttributes redirect) {
        return salvar(null, form, erros, redirect);
    }

    @GetMapping("/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", ServicoForm.de(servicos.buscar(id)));
        return "servico";
    }

    @PostMapping("/{id}")
    public String atualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") ServicoForm form,
            BindingResult erros,
            RedirectAttributes redirect) {
        return salvar(id, form, erros, redirect);
    }

    private String salvar(Long id, ServicoForm form, BindingResult erros, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            return "servico";
        }
        try {
            servicos.salvar(id, form);
        } catch (NomeDeServicoEmUsoException | DataIntegrityViolationException e) {
            // A segunda exceção vem do banco, quando dois envios com o mesmo nome chegam juntos.
            erros.rejectValue("nome", "repetido", "Já existe um serviço com esse nome.");
            return "servico";
        }
        redirect.addFlashAttribute("aviso", "Serviço salvo.");
        return "redirect:/barbeiro/servicos";
    }
}
