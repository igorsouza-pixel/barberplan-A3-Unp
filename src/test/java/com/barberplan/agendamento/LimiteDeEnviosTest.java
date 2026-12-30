package com.barberplan.agendamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LimiteDeEnviosTest {

    private final RelogioAjustavel relogio = new RelogioAjustavel();
    private final LimiteDeEnvios limite = new LimiteDeEnvios(2, 3, relogio);

    @Test
    void bloqueiaSomenteAConexaoQueExagerou() {
        assertThat(limite.permitir("10.0.0.1")).isTrue();
        assertThat(limite.permitir("10.0.0.1")).isTrue();
        assertThat(limite.permitir("10.0.0.1")).isFalse();
        assertThat(limite.permitir("10.0.0.2")).isTrue();
    }

    @Test
    void liberaDepoisDeDezMinutosAteOLimiteDoDia() {
        limite.permitir("10.0.0.1");
        limite.permitir("10.0.0.1");

        relogio.avancar(Duration.ofMinutes(10));
        assertThat(limite.permitir("10.0.0.1")).isTrue();

        relogio.avancar(Duration.ofMinutes(10));
        assertThat(limite.permitir("10.0.0.1")).as("limite diário").isFalse();

        relogio.avancar(Duration.ofDays(1));
        assertThat(limite.permitir("10.0.0.1")).isTrue();
    }

    @Test
    void trataAMesmaFaixaIpv6ComoUmaConexao() {
        assertThat(limite.permitir("2001:db8:0:1::1")).isTrue();
        assertThat(limite.permitir("2001:db8:0:1::2")).isTrue();
        assertThat(limite.permitir("2001:db8:0:1::3")).isFalse();
        assertThat(limite.permitir("2001:db8:0:2::1")).isTrue();
    }

    @Test
    void impedeIniciarComLimiteQueBloqueariaTodosOsClientes() {
        assertThatThrownBy(() -> new LimiteDeEnvios(0, 30, relogio)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new LimiteDeEnvios(10, 0, relogio)).isInstanceOf(IllegalStateException.class);
    }

    private static class RelogioAjustavel extends Clock {
        private Instant agora = Instant.parse("2027-01-04T12:00:00Z");

        void avancar(Duration duracao) {
            agora = agora.plus(duracao);
        }

        @Override
        public Instant instant() {
            return agora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            throw new UnsupportedOperationException();
        }
    }
}
