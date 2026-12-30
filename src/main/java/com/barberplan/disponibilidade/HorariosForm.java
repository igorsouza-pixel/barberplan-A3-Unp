package com.barberplan.disponibilidade;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.springframework.format.annotation.DateTimeFormat;

/** Os sete dias da semana, cada um com até dois períodos. Dia em branco fica fechado. */
public class HorariosForm {

    private final List<DiaForm> dias = Arrays.stream(DayOfWeek.values()).map(DiaForm::new).toList();

    public List<DiaForm> getDias() {
        return dias;
    }

    public static class DiaForm {

        private static final Locale BRASIL = Locale.of("pt", "BR");

        private final DayOfWeek dia;
        @DateTimeFormat(pattern = "HH:mm")
        private LocalTime inicio1;
        @DateTimeFormat(pattern = "HH:mm")
        private LocalTime fim1;
        @DateTimeFormat(pattern = "HH:mm")
        private LocalTime inicio2;
        @DateTimeFormat(pattern = "HH:mm")
        private LocalTime fim2;

        DiaForm(DayOfWeek dia) {
            this.dia = dia;
        }

        void preencher(List<PeriodoAtendimento> periodos) {
            if (!periodos.isEmpty()) {
                inicio1 = periodos.get(0).getInicio();
                fim1 = periodos.get(0).getFim();
            }
            if (periodos.size() > 1) {
                inicio2 = periodos.get(1).getInicio();
                fim2 = periodos.get(1).getFim();
            }
        }

        /** Devolve a mensagem do primeiro problema encontrado, ou null se o dia estiver correto. */
        String erro() {
            if ((inicio1 == null) != (fim1 == null) || (inicio2 == null) != (fim2 == null)) {
                return "Preencha o início e o fim do período, ou deixe os dois em branco.";
            }
            if ((inicio1 != null && !inicio1.isBefore(fim1)) || (inicio2 != null && !inicio2.isBefore(fim2))) {
                return "O início precisa ser antes do fim.";
            }
            if (inicio1 != null && inicio2 != null && inicio2.isBefore(fim1)) {
                return "O segundo período precisa começar depois do primeiro.";
            }
            return null;
        }

        List<PeriodoAtendimento> paraPeriodos() {
            List<PeriodoAtendimento> periodos = new ArrayList<>();
            if (inicio1 != null) {
                periodos.add(new PeriodoAtendimento(dia, inicio1, fim1));
            }
            if (inicio2 != null) {
                periodos.add(new PeriodoAtendimento(dia, inicio2, fim2));
            }
            return periodos;
        }

        DayOfWeek dia() {
            return dia;
        }

        public String getNome() {
            return dia.getDisplayName(TextStyle.FULL, BRASIL);
        }

        public LocalTime getInicio1() {
            return inicio1;
        }

        public void setInicio1(LocalTime inicio1) {
            this.inicio1 = inicio1;
        }

        public LocalTime getFim1() {
            return fim1;
        }

        public void setFim1(LocalTime fim1) {
            this.fim1 = fim1;
        }

        public LocalTime getInicio2() {
            return inicio2;
        }

        public void setInicio2(LocalTime inicio2) {
            this.inicio2 = inicio2;
        }

        public LocalTime getFim2() {
            return fim2;
        }

        public void setFim2(LocalTime fim2) {
            this.fim2 = fim2;
        }
    }
}
