package com.barberplan.disponibilidade;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.DayOfWeek;
import java.time.LocalTime;

/** Faixa de atendimento de um dia da semana, por exemplo segunda das 08:00 às 12:00. */
@Entity
public class PeriodoAtendimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private DayOfWeek diaSemana;
    private LocalTime inicio;
    private LocalTime fim;

    /** Exigido pelo JPA. */
    protected PeriodoAtendimento() {
    }

    public PeriodoAtendimento(DayOfWeek diaSemana, LocalTime inicio, LocalTime fim) {
        this.diaSemana = diaSemana;
        this.inicio = inicio;
        this.fim = fim;
    }

    public boolean contem(LocalTime outroInicio, LocalTime outroFim) {
        return !outroInicio.isBefore(inicio) && !outroFim.isAfter(fim);
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }

    public LocalTime getInicio() {
        return inicio;
    }

    public LocalTime getFim() {
        return fim;
    }
}
