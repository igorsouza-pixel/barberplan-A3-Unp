package com.barberplan.agendamento;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class TelefoneTest {

    @ParameterizedTest
    @CsvSource({
        "(84) 99999-0000,    84999990000",
        "84999990000,        84999990000",
        "+55 84 99999-0000,  84999990000",
        "(84) 3222-0000,     8432220000",
        "55 99999-0000,      55999990000"
    })
    void normalizaFormatosComuns(String digitado, String esperado) {
        assertThat(Telefone.normalizar(digitado)).contains(esperado);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "99999-0000", "(04) 99999-0000", "(84) 89999-0000", "849999900001", "abc"})
    void recusaTelefonesInvalidos(String digitado) {
        assertThat(Telefone.normalizar(digitado)).isEmpty();
    }
}
