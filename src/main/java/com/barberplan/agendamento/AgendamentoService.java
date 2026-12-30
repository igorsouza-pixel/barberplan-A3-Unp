package com.barberplan.agendamento;

import com.barberplan.agendamento.Agenda.Visao;
import com.barberplan.disponibilidade.DisponibilidadeService;
import com.barberplan.servico.Servico;
import com.barberplan.servico.ServicoService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cria, consulta e cancela agendamentos. */
@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentos;
    private final ServicoService servicos;
    private final DisponibilidadeService disponibilidade;
    private final Clock relogio;

    public AgendamentoService(
            AgendamentoRepository agendamentos,
            ServicoService servicos,
            DisponibilidadeService disponibilidade,
            Clock relogio) {
        this.agendamentos = agendamentos;
        this.servicos = servicos;
        this.disponibilidade = disponibilidade;
        this.relogio = relogio;
    }

    /**
     * Reserva o horário. A agenda fica bloqueada até o fim da transação: se dois clientes confirmarem
     * juntos, o segundo espera e só então confere a disponibilidade, já enxergando a reserva do primeiro.
     */
    @Transactional
    public Agendamento agendar(Long servicoId, LocalDate data, LocalTime horario, String nome, String telefone) {
        String telefoneNormalizado = Telefone.normalizar(telefone)
                .orElseThrow(() -> new IllegalArgumentException("Telefone inválido"));

        disponibilidade.bloquearAgenda();
        Servico servico = servicos.buscarAtivo(servicoId);
        if (!disponibilidade.estaDisponivel(servicoId, data, horario)) {
            throw new HorarioIndisponivelException();
        }
        return agendamentos.save(new Agendamento(
                servico, nome.strip(), telefoneNormalizado, data.atTime(horario), relogio.instant()));
    }

    @Transactional(readOnly = true)
    public Agendamento buscar(UUID id) {
        return agendamentos.findComServicoById(id)
                .orElseThrow(() -> new AgendamentoNaoEncontradoException(id));
    }

    /** Sem data, mostra o dia ou a semana atual. */
    @Transactional(readOnly = true)
    public Agenda montarAgenda(Visao visao, LocalDate dataEscolhida) {
        LocalDateTime agora = disponibilidade.agora();
        LocalDate data = dataEscolhida == null ? agora.toLocalDate() : dataEscolhida;
        LocalDate primeiro = visao.primeiroDia(data);
        LocalDate depoisDoUltimo = primeiro.plusDays(visao.quantidadeDeDias());

        Map<LocalDate, List<Agendamento>> porData = agendamentos
                .findByInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
                        primeiro.atStartOfDay(), depoisDoUltimo.atStartOfDay())
                .stream()
                .collect(Collectors.groupingBy(agendamento -> agendamento.getInicio().toLocalDate()));
        List<Agenda.Dia> dias = primeiro.datesUntil(depoisDoUltimo)
                .map(dia -> new Agenda.Dia(dia, porData.getOrDefault(dia, List.of())))
                .toList();
        return new Agenda(visao, data, agora, dias);
    }

    /** Muda o status em vez de apagar: o horário é liberado e o histórico permanece. */
    @Transactional
    public void cancelar(UUID id) {
        buscar(id).cancelar(disponibilidade.agora());
    }
}
