package com.barberplan.disponibilidade;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadoraDeHorariosTest {

    @Test
    void ofereceSomenteHorariosEmQueOServicoCabeNoPeriodo() {
        assertThat(CalculadoraDeHorarios.calcular(List.of(periodo("08:00", "10:00")), 60, 30))
                .containsExactly(hora("08:00"), hora("08:30"), hora("09:00"));
    }

    @Test
    void naoAtravessaOAlmoco() {
        var periodos = List.of(periodo("11:00", "12:00"), periodo("14:00", "15:00"));

        assertThat(CalculadoraDeHorarios.calcular(periodos, 60, 30))
                .containsExactly(hora("11:00"), hora("14:00"));
    }

    @Test
    void aceitaDuracaoDiferenteDoIntervalo() {
        assertThat(CalculadoraDeHorarios.calcular(List.of(periodo("08:00", "09:30")), 45, 30))
                .containsExactly(hora("08:00"), hora("08:30"));
    }

    @Test
    void terminaMesmoComPeriodoPertoDaMeiaNoite() {
        assertThat(CalculadoraDeHorarios.calcular(List.of(periodo("22:30", "23:59")), 30, 30))
                .containsExactly(hora("22:30"), hora("23:00"));
    }

    @Test
    void diaSemPeriodoNaoTemHorarios() {
        assertThat(CalculadoraDeHorarios.calcular(List.of(), 30, 30)).isEmpty();
    }

    private static PeriodoAtendimento periodo(String inicio, String fim) {
        return new PeriodoAtendimento(DayOfWeek.MONDAY, hora(inicio), hora(fim));
    }

    private static LocalTime hora(String texto) {
        return LocalTime.parse(texto);
    }
}
