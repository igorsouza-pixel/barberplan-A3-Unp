package com.barberplan.servico;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** O Spring Data gera as consultas a partir do nome dos métodos. */
public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findByAtivoTrueOrderById();

    Optional<Servico> findByIdAndAtivoTrue(Long id);

    Optional<Servico> findByNomeIgnoreCase(String nome);
}
