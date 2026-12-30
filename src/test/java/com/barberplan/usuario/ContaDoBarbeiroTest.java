package com.barberplan.usuario;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ContaDoBarbeiroTest {

    @ParameterizedTest
    @CsvSource({"carlos, curta", "carlos, ''", "'', senha-de-teste"})
    void impedeIniciarComLoginOuSenhaInadequados(String login, String senha) {
        // A validação acontece antes de usar o banco, por isso não é preciso informá-lo.
        assertThatThrownBy(() -> new ContaDoBarbeiro(null, null, login, senha).run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("BARBERPLAN_BARBEIRO");
    }
}
