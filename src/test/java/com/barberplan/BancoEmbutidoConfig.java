package com.barberplan;

import com.zaxxer.hikari.HikariDataSource;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/** Sobe um PostgreSQL real e temporário. Os dados somem quando a aplicação para. */
@TestConfiguration(proxyBeanMethods = false)
public class BancoEmbutidoConfig {

    @Bean(destroyMethod = "close")
    EmbeddedPostgres postgresEmbutido() throws IOException {
        return EmbeddedPostgres.start();
    }

    /** Reaproveita conexões, como em produção. Abrir uma por consulta deixaria a demonstração lenta. */
    @Bean
    HikariDataSource dataSource(EmbeddedPostgres postgresEmbutido) {
        HikariDataSource conexoes = new HikariDataSource();
        conexoes.setDataSource(postgresEmbutido.getPostgresDatabase());
        return conexoes;
    }
}
