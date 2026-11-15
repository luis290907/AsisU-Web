package co.edu.asisu.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

import com.zaxxer.hikari.HikariDataSource;

class DataSourceConfigurationTests {

    @Test
    void databaseUrlInyectadaPorSpringPrevaleceSobreAsisuDbUrlIncompleta() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:postgresql:///");
        properties.setUsername("local-user");
        properties.setPassword("local-password");

        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("testRailway", Map.of(
                    "DATABASE_URL",
                    "postgresql://rail-user:p%40ss%3Aword%2B1@postgres.railway.internal:6543/asisu?sslmode=require")));
            context.registerBean(DataSourceProperties.class, () -> properties);
            context.register(DataSourceConfiguration.class);
            context.refresh();

            HikariDataSource dataSource = context.getBean(HikariDataSource.class);
            assertEquals("jdbc:postgresql://postgres.railway.internal:6543/asisu?sslmode=require",
                    dataSource.getJdbcUrl());
            assertEquals("rail-user", dataSource.getUsername());
            assertEquals("p@ss:word+1", dataSource.getPassword());
            assertEquals(1, context.getBeansOfType(javax.sql.DataSource.class).size());
        }
    }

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

    @Test
    void urlPostgresqlIncompletaFallaConMensajeSeguro() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:postgresql:///");

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> DataSourceConfiguration.buildDataSource(properties, ""));
        assertTrue(exception.getMessage().contains("Configure DATABASE_URL"));
        org.junit.jupiter.api.Assertions.assertFalse(exception.getMessage().contains("password"));
    }
}
