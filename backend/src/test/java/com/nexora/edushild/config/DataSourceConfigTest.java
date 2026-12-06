package com.nexora.edushild.config;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;

import static org.assertj.core.api.Assertions.assertThat;

class DataSourceConfigTest {
    private final DataSourceConfig config = new DataSourceConfig();

    @Test
    void convertsRenderPostgresConnectionStringToJdbcUrl() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("postgresql://user:devpass@db.example:5432/edushild");

        try (HikariDataSource dataSource = (HikariDataSource) config.dataSource(properties)) {
            assertThat(dataSource.getJdbcUrl())
                    .isEqualTo("jdbc:postgresql://user:devpass@db.example:5432/edushild");
        }
    }

    @Test
    void leavesJdbcUrlUnchanged() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:postgresql://localhost:5432/edushild");

        try (HikariDataSource dataSource = (HikariDataSource) config.dataSource(properties)) {
            assertThat(dataSource.getJdbcUrl()).isEqualTo("jdbc:postgresql://localhost:5432/edushild");
        }
    }
}
