package com.barberplan.disponibilidade;

import java.time.DayOfWeek;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PeriodoAtendimentoRepository extends JpaRepository<PeriodoAtendimento, Long> {

    List<PeriodoAtendimento> findByDiaSemanaOrderByInicio(DayOfWeek diaSemana);

    List<PeriodoAtendimento> findAllByOrderByInicio();
}
