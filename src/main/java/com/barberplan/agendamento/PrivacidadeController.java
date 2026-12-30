package com.barberplan.agendamento;

import com.barberplan.agendamento.PrivacidadeService.Exclusao;
import com.barberplan.disponibilidade.ConfiguracaoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Aviso público de privacidade e exclusão dos dados de um cliente pelo barbeiro. */
@Controller
public class PrivacidadeController {

    private final PrivacidadeService privacidade;
    private final ConfiguracaoService configuracao;
    private final int diasDeBackup;

    public PrivacidadeController(
            PrivacidadeService privacidade,
            ConfiguracaoService configuracao,
            @Value("${barberplan.dias-de-backup}") int diasDeBackup) {
        this.privacidade = privacidade;
        this.configuracao = configuracao;
        this.diasDeBackup = diasDeBackup;
    }

    @GetMapping("/privacidade")
    public String aviso(Model model) {
        var dados = configuracao.lerDadosGerais();
        model.addAttribute("nomeBarbearia", dados.getNomeBarbearia());
        model.addAttribute("contato", dados.getContato());
        model.addAttribute("mesesDeRetencao", dados.getMesesDeRetencao());
        model.addAttribute("diasDeBackup", diasDeBackup);
        return "privacidade";
    }

    @PostMapping("/barbeiro/clientes/excluir")
    public String excluirCliente(@RequestParam String telefone, RedirectAttributes redirect) {
        redirect.addFlashAttribute("aviso", excluir(telefone));
        return "redirect:/barbeiro/configuracoes";
    }

    private String excluir(String telefone) {
        if (Telefone.normalizar(telefone).isEmpty()) {
            return "Nada foi excluído: informe um telefone com DDD, como (84) 99999-0000.";
        }
        Exclusao exclusao = privacidade.excluirDadosDoCliente(telefone);
        String mensagem = "Registros excluídos: " + exclusao.excluidos() + ".";
        if (exclusao.mantidos() > 0) {
            mensagem += " Agendamentos futuros mantidos: " + exclusao.mantidos()
                    + ". Cancele-os na agenda e repita a exclusão.";
        }
        return mensagem;
    }
}
