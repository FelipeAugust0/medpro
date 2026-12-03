package com.medpro.medpro;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "DB_URL=jdbc:h2:mem:medpro_postgresql;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "DB_USER=sa",
    "DB_PASSWORD=",
    "spring.flyway.locations=classpath:db/postgresql"
})
@ActiveProfiles("test")
class PostgresMigrationCompatibilityTests {
    @Autowired JdbcTemplate jdbc;

    @Test
    void aplicarMigracoesEValidarEsquema() {
        assertThat(jdbc.queryForObject("select count(*) from usuarios", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from consultas", Integer.class)).isZero();
    }
}
