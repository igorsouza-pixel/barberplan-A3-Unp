package com.barberplan.disponibilidade;

import com.barberplan.agendamento.Agendamento;
import com.barberplan.agendamento.AgendamentoRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lê e altera o funcionamento da barbearia. Nenhuma alteração cancela agendamentos já feitos.
 * As que mudam os horários bloqueiam a agenda, para não ocorrer no meio de uma reserva.
 */
@Service
@Transactional
public class ConfiguracaoService {

    private final ConfiguracaoRepository configuracoes;
    private final PeriodoAtendimentoRepository periodos;
    private final DataBloqueadaRepository datasBloqueadas;
    private final AgendamentoRepository agendamentos;
    private final DisponibilidadeService disponibilidade;

    public ConfiguracaoService(
            ConfiguracaoRepository configuracoes,
            PeriodoAtendimentoRepository periodos,
            DataBloqueadaRepository datasBloqueadas,
            AgendamentoRepository agendamentos,
            DisponibilidadeService disponibilidade) {
        this.configuracoes = configuracoes;
        this.periodos = periodos;
        this.datasBloqueadas = datasBloqueadas;
        this.agendamentos = agendamentos;
        this.disponibilidade = disponibilidade;
    }

    @Transactional(readOnly = true)
    public ConfiguracaoForm lerDadosGerais() {
        return ConfiguracaoForm.de(configuracoes.buscar());
    }

    public void salvarDadosGerais(ConfiguracaoForm form) {
        configuracoes.buscarComBloqueio().atualizar(
                form.getNomeBarbearia().strip(),
                form.getContato().strip(),
                form.getIntervaloMinutos(),
                form.getAntecedenciaMaximaDias(),
                form.getMesesDeRetencao());
    }

    @Transactional(readOnly = true)
    public HorariosForm lerHorarios() {
        Map<DayOfWeek, List<PeriodoAtendimento>> porDia = periodosPorDia();
        HorariosForm form = new HorariosForm();
        form.getDias().forEach(dia -> dia.preencher(porDia.getOrDefault(dia.dia(), List.of())));
        return form;
    }

    /** Substitui a semana inteira. */
    public void salvarHorarios(HorariosForm form) {
        disponibilidade.bloquearAgenda();
        periodos.deleteAllInBatch();
        periodos.saveAll(form.getDias().stream().flatMap(dia -> dia.paraPeriodos().stream()).toList());
    }

    @Transactional(readOnly = true)
    public List<DataBloqueada> listarDatasBloqueadas() {
        return datasBloqueadas.findByDataGreaterThanEqualOrderByData(disponibilidade.agora().toLocalDate());
    }

    /** Bloqueia todos os dias do intervalo. Um dia que já estava bloqueado recebe o novo motivo. */
    public void bloquear(LocalDate primeiro, LocalDate ultimo, String motivo) {
        disponibilidade.bloquearAgenda();
        String motivoLimpo = motivo == null || motivo.isBlank() ? null : motivo.strip();
        datasBloqueadas.saveAll(primeiro.datesUntil(ultimo.plusDays(1))
                .map(data -> new DataBloqueada(data, motivoLimpo))
                .toList());
    }

    public void desbloquear(LocalDate data) {
        disponibilidade.bloquearAgenda();
        listarDatasBloqueadas().stream()
                .filter(bloqueada -> bloqueada.getData().equals(data))
                .forEach(datasBloqueadas::delete);
    }

    /** Agendamentos futuros que uma mudança deixou em dia ou horário sem atendimento. O barbeiro decide o que fazer. */
    @Transactional(readOnly = true)
    public List<Agendamento> listarForaDoAtendimento() {
        Map<DayOfWeek, List<PeriodoAtendimento>> porDia = periodosPorDia();
        Set<LocalDate> bloqueadas = new HashSet<>(
                listarDatasBloqueadas().stream().map(DataBloqueada::getData).toList());

        return agendamentos.buscarAtivosAPartirDe(disponibilidade.agora()).stream()
                .filter(agendamento -> {
                    LocalDate data = agendamento.getInicio().toLocalDate();
                    return bloqueadas.contains(data)
                            || porDia.getOrDefault(data.getDayOfWeek(), List.of()).stream()
                                    .noneMatch(periodo -> periodo.contem(
                                            agendamento.getInicio().toLocalTime(), agendamento.getFim().toLocalTime()));
                })
                .toList();
    }

    private Map<DayOfWeek, List<PeriodoAtendimento>> periodosPorDia() {
        return periodos.findAllByOrderByInicio().stream()
                .collect(Collectors.groupingBy(PeriodoAtendimento::getDiaSemana));
    }
}
