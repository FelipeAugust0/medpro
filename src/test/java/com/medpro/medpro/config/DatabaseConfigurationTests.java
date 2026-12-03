package com.medpro.medpro.config;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DatabaseConfigurationTests {
    @Test
    void converterUrlInternaDoRenderParaJdbc() {
        var fonte = (HikariDataSource) new DatabaseConfiguration().dataSource(
            "postgresql://usuario:senha@internal-host:5432/medpro_api", "usuario", "senha");
        assertThat(fonte.getJdbcUrl()).isEqualTo("jdbc:postgresql://internal-host:5432/medpro_api");
        assertThat(fonte.getUsername()).isEqualTo("usuario");
        assertThat(fonte.getPassword()).isEqualTo("senha");
        fonte.close();
    }
}
