package com.barberplan.disponibilidade;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DataBloqueadaRepository extends JpaRepository<DataBloqueada, LocalDate> {

    List<DataBloqueada> findByDataGreaterThanEqualOrderByData(LocalDate data);
}
