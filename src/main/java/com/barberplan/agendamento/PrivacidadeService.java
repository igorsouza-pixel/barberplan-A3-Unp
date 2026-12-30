package com.barberplan.agendamento;

import com.barberplan.disponibilidade.ConfiguracaoRepository;
import com.barberplan.disponibilidade.DisponibilidadeService;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Exclui dados pessoais que a barbearia não precisa mais guardar. */
@Service
@Transactional
public class PrivacidadeService {

    /** Quantos registros foram excluídos e quantos agendamentos futuros foram mantidos. */
    public record Exclusao(int excluidos, long mantidos) {
    }

    private static final Logger LOG = LoggerFactory.getLogger(PrivacidadeService.class);

    private final AgendamentoRepository agendamentos;
    private final ConfiguracaoRepository configuracoes;
    private final DisponibilidadeService disponibilidade;

    public PrivacidadeService(
            AgendamentoRepository agendamentos,
            ConfiguracaoRepository configuracoes,
            DisponibilidadeService disponibilidade) {
        this.agendamentos = agendamentos;
        this.configuracoes = configuracoes;
        this.disponibilidade = disponibilidade;
    }

    /** Roda um minuto depois de iniciar e, a partir daí, uma vez por dia. */
    @Scheduled(initialDelay = 1, fixedDelay = 24 * 60, timeUnit = TimeUnit.MINUTES)
    public int excluirAntigos() {
        LocalDateTime limite = disponibilidade.agora().minusMonths(configuracoes.buscar().getMesesDeRetencao());
        int excluidos = agendamentos.excluirTerminadosAntesDe(limite);
        if (excluidos > 0) {
            LOG.info("{} agendamentos antigos excluídos.", excluidos);
        }
        return excluidos;
    }

    /** Atende ao pedido de um cliente. Agendamentos futuros ativos ficam: é preciso cancelá-los antes. */
    public Exclusao excluirDadosDoCliente(String telefone) {
        String normalizado = Telefone.normalizar(telefone)
                .orElseThrow(() -> new IllegalArgumentException("Telefone inválido"));
        int excluidos = agendamentos.excluirEncerradosDoTelefone(normalizado, disponibilidade.agora());
        return new Exclusao(excluidos, agendamentos.countByTelefone(normalizado));
    }
}
