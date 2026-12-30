package com.barberplan.agendamento;

import com.barberplan.comum.ContadorPorConexao;
import com.barberplan.comum.ContadorPorConexao.Limite;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Limita quantos agendamentos a mesma conexão pode enviar, sem olhar o telefone do cliente. */
@Component
public class LimiteDeEnvios {

    private final ContadorPorConexao contador;

    public LimiteDeEnvios(
            @Value("${barberplan.limite-de-envios.por-dez-minutos}") int porDezMinutos,
            @Value("${barberplan.limite-de-envios.por-dia}") int porDia,
            Clock relogio) {
        // Com zero, nenhum cliente conseguiria agendar. É melhor avisar ao iniciar.
        if (porDezMinutos < 1 || porDia < 1) {
            throw new IllegalStateException(
                    "BARBERPLAN_ENVIOS_POR_DEZ_MINUTOS e BARBERPLAN_ENVIOS_POR_DIA devem ser maiores que zero.");
        }
        this.contador = new ContadorPorConexao(relogio,
                new Limite(porDezMinutos, Duration.ofMinutes(10)),
                new Limite(porDia, Duration.ofDays(1)));
    }

    public boolean permitir(String enderecoIp) {
        return contador.permitir(enderecoIp);
    }
}
