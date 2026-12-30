package com.barberplan.disponibilidade;

import java.time.LocalDate;

/** Primeira e última datas em que é possível agendar, ambas incluídas. */
public record JanelaDeAgendamento(LocalDate primeira, LocalDate ultima) {

    public boolean contem(LocalDate data) {
        return !data.isBefore(primeira) && !data.isAfter(ultima);
    }
}
