package com.barberplan.agendamento;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AgendamentoRepository extends JpaRepository<Agendamento, UUID> {

    /** Agendamentos ativos que ocupam qualquer parte do intervalo informado. */
    @Query("""
            select a from Agendamento a
            where a.status = com.barberplan.agendamento.StatusAgendamento.AGENDADO
              and a.inicio < :fim and a.fim > :inicio
            """)
    List<Agendamento> buscarAtivosEntre(LocalDateTime inicio, LocalDateTime fim);

    @Query("""
            select a from Agendamento a join fetch a.servico
            where a.status = com.barberplan.agendamento.StatusAgendamento.AGENDADO and a.inicio >= :inicio
            order by a.inicio
            """)
    List<Agendamento> buscarAtivosAPartirDe(LocalDateTime inicio);

    @Modifying
    @Query("delete from Agendamento a where a.fim < :limite")
    int excluirTerminadosAntesDe(LocalDateTime limite);

    /** Exclui os cancelados e os que já terminaram. */
    @Modifying
    @Query("""
            delete from Agendamento a
            where a.telefone = :telefone
              and (a.fim <= :agora or a.status = com.barberplan.agendamento.StatusAgendamento.CANCELADO)
            """)
    int excluirEncerradosDoTelefone(String telefone, LocalDateTime agora);

    long countByTelefone(String telefone);

    /** Todos os que começam no intervalo, inclusive os cancelados. Traz o serviço na mesma consulta. */
    @EntityGraph(attributePaths = "servico")
    List<Agendamento> findByInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
            LocalDateTime inicio, LocalDateTime fim);

    @EntityGraph(attributePaths = "servico")
    Optional<Agendamento> findComServicoById(UUID id);
}
