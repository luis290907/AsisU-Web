package co.edu.asisu.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;

import com.zaxxer.hikari.HikariDataSource;

class DataSourceConfigurationTests {

    @Test
    void convierteDatabaseUrlDeRailwayYExtraeCredencialesSinConectarse() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:postgresql://localhost:5432/local");
        properties.setUsername("local-user");
        properties.setPassword("local-password");

        HikariDataSource dataSource = DataSourceConfiguration.buildDataSource(properties,
                "postgresql://rail-user:p%40ss%3Aword%2B1@postgres.railway.internal:6543/asisu?sslmode=require");
        try {
            assertEquals("jdbc:postgresql://postgres.railway.internal:6543/asisu?sslmode=require",
                    dataSource.getJdbcUrl());
            assertEquals("rail-user", dataSource.getUsername());
            assertEquals("p@ss:word+1", dataSource.getPassword());
            assertEquals("org.postgresql.Driver", dataSource.getDriverClassName());
        } finally {
            dataSource.close();
        }
    }

    @Test
    void conservaLaConfiguracionLocalCuandoNoHayDatabaseUrl() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:postgresql://localhost:5432/asisu");
        properties.setUsername("local-user");
        properties.setPassword("local-password");
        properties.setDriverClassName("org.postgresql.Driver");

        HikariDataSource dataSource = DataSourceConfiguration.buildDataSource(properties, " ");
        try {
            assertEquals("jdbc:postgresql://localhost:5432/asisu", dataSource.getJdbcUrl());
            assertEquals("local-user", dataSource.getUsername());
            assertEquals("local-password", dataSource.getPassword());
            assertEquals("org.postgresql.Driver", dataSource.getDriverClassName());
        } finally {
            dataSource.close();
        }
    }
}
