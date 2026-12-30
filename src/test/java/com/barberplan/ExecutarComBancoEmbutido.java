package com.barberplan;

import org.springframework.boot.SpringApplication;
import org.springframework.util.StringUtils;

/** Abre o sistema para demonstração, sem PostgreSQL instalado: mvnw spring-boot:test-run */
public class ExecutarComBancoEmbutido {

    public static void main(String[] args) {
        // Conta de demonstração: só existe neste banco temporário, acessível apenas neste computador.
        String[] demonstracao = {
            "--server.address=localhost",
            "--barberplan.barbeiro.login=barbeiro",
            "--barberplan.barbeiro.senha=demonstracao"
        };
        SpringApplication.from(BarberPlanApplication::main)
                .with(BancoEmbutidoConfig.class)
                .run(StringUtils.concatenateStringArrays(demonstracao, args));
    }
}
