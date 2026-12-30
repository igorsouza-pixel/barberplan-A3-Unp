package com.barberplan.disponibilidade;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Divide os períodos de atendimento em horários de início.
 * É Java puro, sem Spring nem banco, para que a regra possa ser testada isoladamente.
 */
final class CalculadoraDeHorarios {

    private CalculadoraDeHorarios() {
    }

    /** Um horário só é oferecido se o serviço terminar dentro do mesmo período. */
    static List<LocalTime> calcular(List<PeriodoAtendimento> periodos, int duracaoMinutos, int intervaloMinutos) {
        List<LocalTime> horarios = new ArrayList<>();
        for (PeriodoAtendimento periodo : periodos) {
            // A conta é em minutos do dia porque LocalTime volta para 00:00 ao passar da meia-noite.
            int fim = minutosDoDia(periodo.getFim());
            for (int inicio = minutosDoDia(periodo.getInicio());
                    inicio + duracaoMinutos <= fim;
                    inicio += intervaloMinutos) {
                horarios.add(LocalTime.of(inicio / 60, inicio % 60));
            }
        }
        return horarios;
    }

    private static int minutosDoDia(LocalTime horario) {
        return horario.getHour() * 60 + horario.getMinute();
    }
}
