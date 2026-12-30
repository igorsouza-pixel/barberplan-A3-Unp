package com.barberplan.disponibilidade;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ConfiguracaoRepository extends JpaRepository<Configuracao, Integer> {

    default Configuracao buscar() {
        return findById(Configuracao.ID_UNICO)
                .orElseThrow(() -> new IllegalStateException("Configuração da barbearia ausente"));
    }

    /** SELECT ... FOR UPDATE: outra transação que peça o mesmo bloqueio espera esta terminar. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Configuracao c")
    Configuracao buscarComBloqueio();
}
