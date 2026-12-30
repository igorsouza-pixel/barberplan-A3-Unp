package com.barberplan.disponibilidade;

import com.barberplan.agendamento.Agendamento;
import com.barberplan.agendamento.AgendamentoRepository;
import com.barberplan.servico.Servico;
import com.barberplan.servico.ServicoService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Reúne as regras que decidem quais horários podem ser oferecidos ao cliente. */
@Service
@Transactional(readOnly = true)
public class DisponibilidadeService {

    private final ServicoService servicos;
    private final PeriodoAtendimentoRepository periodos;
    private final DataBloqueadaRepository datasBloqueadas;
    private final ConfiguracaoRepository configuracoes;
    private final AgendamentoRepository agendamentos;
    private final Clock relogio;

    public DisponibilidadeService(
            ServicoService servicos,
            PeriodoAtendimentoRepository periodos,
            DataBloqueadaRepository datasBloqueadas,
            ConfiguracaoRepository configuracoes,
            AgendamentoRepository agendamentos,
            Clock relogio) {
        this.servicos = servicos;
        this.periodos = periodos;
        this.datasBloqueadas = datasBloqueadas;
        this.configuracoes = configuracoes;
        this.agendamentos = agendamentos;
        this.relogio = relogio;
    }

    public String nomeDaBarbearia() {
        return configuracoes.buscar().getNomeBarbearia();
    }

    /** Pode ser nulo, se o barbeiro ainda não preencheu. */
    public String contatoDaBarbearia() {
        return configuracoes.buscar().getContato();
    }

    public JanelaDeAgendamento janelaDeAgendamento() {
        Configuracao configuracao = configuracoes.buscar();
        return janela(configuracao, agora(configuracao).toLocalDate());
    }

    public List<LocalTime> listarHorarios(Long servicoId, LocalDate data) {
        Servico servico = servicos.buscarAtivo(servicoId);
        Configuracao configuracao = configuracoes.buscar();
        LocalDateTime agora = agora(configuracao);

        if (!janela(configuracao, agora.toLocalDate()).contem(data) || datasBloqueadas.existsById(data)) {
            return List.of();
        }

        List<Agendamento> ocupados =
                agendamentos.buscarAtivosEntre(data.atStartOfDay(), data.plusDays(1).atStartOfDay());

        return CalculadoraDeHorarios.calcular(
                        periodos.findByDiaSemanaOrderByInicio(data.getDayOfWeek()),
                        servico.getDuracaoMinutos(),
                        configuracao.getIntervaloMinutos())
                .stream()
                .filter(horario -> data.atTime(horario).isAfter(agora))
                .filter(horario -> estaLivre(ocupados, data.atTime(horario), servico.getDuracaoMinutos()))
                .toList();
    }

    public boolean estaDisponivel(Long servicoId, LocalDate data, LocalTime horario) {
        return listarHorarios(servicoId, data).contains(horario);
    }

    /** Faz as reservas acontecerem uma de cada vez. Só tem efeito dentro da transação de quem chama. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void bloquearAgenda() {
        configuracoes.buscarComBloqueio();
    }

    private static boolean estaLivre(List<Agendamento> ocupados, LocalDateTime inicio, int duracaoMinutos) {
        LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);
        return ocupados.stream().noneMatch(agendamento -> agendamento.conflitaCom(inicio, fim));
    }

    public LocalDateTime agora() {
        return agora(configuracoes.buscar());
    }

    /** Data e hora no fuso da barbearia, que pode ser diferente do fuso do servidor. */
    private LocalDateTime agora(Configuracao configuracao) {
        return LocalDateTime.ofInstant(relogio.instant(), configuracao.getFusoHorario());
    }

    private JanelaDeAgendamento janela(Configuracao configuracao, LocalDate hoje) {
        return new JanelaDeAgendamento(hoje, hoje.plusDays(configuracao.getAntecedenciaMaximaDias()));
    }
}
