package com.barberplan.agendamento;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/** Agenda pronta para exibição: os dias de uma visão, cada um com seus agendamentos. */
public record Agenda(Visao visao, LocalDate data, LocalDateTime agora, List<Dia> dias) {

    public enum Visao {
        DIA, SEMANA;

        /** A semana começa na segunda-feira. */
        LocalDate primeiroDia(LocalDate data) {
            return this == DIA ? data : data.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        }

        int quantidadeDeDias() {
            return this == DIA ? 1 : 7;
        }
    }

    public record Dia(LocalDate data, List<Agendamento> agendamentos) {

        public long quantidadeDeAtivos() {
            return agendamentos.stream().filter(Agendamento::isAtivo).count();
        }
    }

    public LocalDate anterior() {
        return data.minusDays(visao.quantidadeDeDias());
    }

    public LocalDate proxima() {
        return data.plusDays(visao.quantidadeDeDias());
    }

    public LocalDate hoje() {
        return agora.toLocalDate();
    }

    public boolean podeCancelar(Agendamento agendamento) {
        return agendamento.podeSerCancelado(agora);
    }
}
