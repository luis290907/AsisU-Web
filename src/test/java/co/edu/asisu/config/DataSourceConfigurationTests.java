package co.edu.asisu.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import com.zaxxer.hikari.HikariConfig;

class DataSourceConfigurationTests {

    private static final String RAILWAY_URL =
            "postgresql://rail-user:p%40ss%3Aword%2B1@postgres.railway.internal:6543/asisu?sslmode=require";

    @Test
    void usaDatabaseUrlValidaYExtraeCredenciales() {
        HikariConfig ds = create(Map.of("DATABASE_URL", RAILWAY_URL), validLocalProperties());
        assertEquals("jdbc:postgresql://postgres.railway.internal:6543/asisu?sslmode=require", ds.getJdbcUrl());
        assertEquals("rail-user", ds.getUsername());
        assertEquals("p@ss:word+1", ds.getPassword());
    }

    @Test
    void usaRespaldoLocalSoloCuandoDatabaseUrlEstaAusente() {
        DataSourceProperties properties = validLocalProperties();
        HikariConfig ds = create(Map.of(), properties);
        assertEquals("jdbc:postgresql://localhost:5432/asisu", ds.getJdbcUrl());
        assertEquals("local-user", ds.getUsername());
        assertEquals("local-password", ds.getPassword());
    }

    @Test
    void databaseUrlVaciaFallaSinUsarElRespaldo() {
        assertConfigFails(Map.of("DATABASE_URL", ""), validLocalProperties(), "DATABASE_URL");
    }

    @Test
    void databaseUrlInvalidaFallaSinUsarElRespaldoNiExponerElValor() {
        String secretUrl = "mysql://secret-user:secret-password@host/db";
        IllegalStateException error = assertConfigFails(Map.of("DATABASE_URL", secretUrl), validLocalProperties(),
                "DATABASE_URL");
        assertFalse(error.getMessage().contains("secret"));
    }

    @Test
    void respaldoLocalIncompletoFalla() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:postgresql://localhost:5432/asisu");
        properties.setUsername("local-user");
        assertConfigFails(Map.of(), properties, "local");
    }

    @Test
    void databaseUrlTienePrioridadAbsolutaSobreRespaldoLocal() {
        DataSourceProperties properties = validLocalProperties();
        properties.setUrl("jdbc:postgresql:///invalid");
        HikariConfig ds = create(Map.of("DATABASE_URL", RAILWAY_URL), properties);
        assertTrue(ds.getJdbcUrl().startsWith("jdbc:postgresql://postgres.railway.internal:6543/"));
        assertEquals("rail-user", ds.getUsername());
    }

    @Test
    void propiedadesHikariNoPuedenSobrescribirConexionSeleccionada() {
        Map<String, Object> props = Map.of(
                "DATABASE_URL", RAILWAY_URL,
                "spring.datasource.hikari.jdbc-url", "jdbc:postgresql://attacker.invalid/other",
                "spring.datasource.hikari.username", "hikari-user",
                "spring.datasource.hikari.password", "hikari-password",
                "spring.datasource.hikari.maximum-pool-size", "7",
                "spring.datasource.hikari.data-source-properties.user", "property-user",
                "spring.datasource.hikari.data-source-properties.password", "property-password");
        HikariConfig ds = create(props, validLocalProperties());
        assertEquals("jdbc:postgresql://postgres.railway.internal:6543/asisu?sslmode=require", ds.getJdbcUrl());
        assertEquals("rail-user", ds.getUsername());
        assertEquals("p@ss:word+1", ds.getPassword());
        assertEquals(7, ds.getMaximumPoolSize());
        assertFalse(ds.getDataSourceProperties().containsKey("user"));
        assertFalse(ds.getDataSourceProperties().containsKey("password"));
    }

    private static DataSourceProperties validLocalProperties() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:postgresql://localhost:5432/asisu");
        properties.setUsername("local-user");
        properties.setPassword("local-password");
        properties.setDriverClassName("org.postgresql.Driver");
        return properties;
    }

    private static HikariConfig create(Map<String, Object> values, DataSourceProperties local) {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("test", values));
        return DataSourceConfiguration.buildConfig(local, environment);
    }

    private static IllegalStateException assertConfigFails(Map<String, Object> values, DataSourceProperties properties,
            String messageFragment) {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> create(values, properties));
        assertTrue(exception.getMessage().toLowerCase().contains(messageFragment.toLowerCase()));
        return exception;
    }
}
