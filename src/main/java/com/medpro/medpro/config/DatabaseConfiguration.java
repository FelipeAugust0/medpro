package com.medpro.medpro.config;

import com.zaxxer.hikari.HikariDataSource;
import java.net.URI;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfiguration {
    @Bean
    @ConditionalOnProperty(name = "DB_URL")
    DataSource dataSource(@Value("${DB_URL}") String dbUrl,
            @Value("${DB_USER:${DB_USERNAME:root}}") String user,
            @Value("${DB_PASSWORD:}") String password) {
        String jdbcUrl = dbUrl;
        if (dbUrl.startsWith("postgresql://") || dbUrl.startsWith("postgres://")) {
            URI uri = URI.create(dbUrl);
            jdbcUrl = "jdbc:postgresql://" + uri.getHost()
                + (uri.getPort() < 0 ? "" : ":" + uri.getPort()) + uri.getRawPath();
        }
        var dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(jdbcUrl);
        dataSource.setUsername(user);
        dataSource.setPassword(password);
        return dataSource;
    }
}
