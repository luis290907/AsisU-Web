package co.edu.asisu.config;

import java.net.URI;
import java.util.Locale;
import java.util.Map;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;

/** Selecciona una única conexión para JPA y Flyway sin permitir overrides de credenciales. */
@Configuration(proxyBeanMethods = false)
class DataSourceConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataSourceConfiguration.class);

    @Bean
    @Primary
    HikariDataSource dataSource(DataSourceProperties properties, Environment environment) {
        return new HikariDataSource(buildConfig(properties, environment));
    }

    static HikariConfig buildConfig(DataSourceProperties properties, Environment environment) {
        boolean railwayPresent = environment.containsProperty("DATABASE_URL");
        String source = railwayPresent ? "DATABASE_URL" : "ASISU_DB_URL";
        try {
            HikariConfig config = new HikariConfig();
            Binder.get(environment).bind("spring.datasource.hikari", Bindable.ofInstance(config));

            // Se descartan formas alternativas de conexión y credenciales en las propiedades Hikari.
            config.setDataSource(null);
            config.setDataSourceClassName(null);
            config.setDataSourceJNDI(null);
            removeConnectionOverrides(config);

            if (railwayPresent) {
                String rawUrl = environment.getProperty("DATABASE_URL");
                RailwayDatabaseUrl connection = RailwayDatabaseUrl.parse(rawUrl);
                config.setJdbcUrl(connection.jdbcUrl());
                config.setUsername(connection.username());
                config.setPassword(connection.password());
                config.setDriverClassName("org.postgresql.Driver");
            } else {
                String url = properties.getUrl();
                validateLocalUrl(url);
                boolean embeddedTestDatabase = url.startsWith("jdbc:h2:");
                if (!embeddedTestDatabase && (properties.getUsername() == null || properties.getUsername().isBlank()
                        || properties.getPassword() == null || properties.getPassword().isEmpty())) {
                    throw new IllegalStateException("La configuración local de PostgreSQL está incompleta.");
                }
                config.setJdbcUrl(url);
                config.setUsername(properties.getUsername());
                config.setPassword(properties.getPassword());
                config.setDriverClassName(properties.getDriverClassName() == null
                        ? "org.postgresql.Driver" : properties.getDriverClassName());
            }
            LOGGER.info("DataSource de AsisU validado: fuente={}, configuración válida=true", source);
            return config;
        } catch (RuntimeException exception) {
            LOGGER.warn("DataSource de AsisU validado: fuente={}, configuración válida=false", source);
            if (railwayPresent) {
                throw new IllegalStateException(
                        "DATABASE_URL está presente, pero vacía o inválida. Corrija su formato PostgreSQL.");
            }
            throw new IllegalStateException(
                    "La configuración local de PostgreSQL está incompleta o inválida. Revise ASISU_DB_URL y sus credenciales.");
        }
    }

    private static void removeConnectionOverrides(HikariConfig config) {
        Map<Object, Object> properties = config.getDataSourceProperties();
        properties.keySet().removeIf(key -> {
            String name = String.valueOf(key).toLowerCase(Locale.ROOT);
            return name.equals("user") || name.equals("username") || name.equals("password");
        });
    }

    private static void validateLocalUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("URL local ausente");
        }
        if (url.startsWith("jdbc:h2:") && url.length() > "jdbc:h2:".length()) {
            return;
        }
        try {
            URI uri = new URI(url.startsWith("jdbc:") ? url.substring("jdbc:".length()) : url);
            String path = uri.getRawPath();
            if (!"postgresql".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null || uri.getHost().isBlank()
                    || path == null || path.length() < 2 || !path.startsWith("/")) {
                throw new IllegalStateException("URL local incompleta");
            }
        } catch (java.net.URISyntaxException exception) {
            throw new IllegalStateException("URL local inválida");
        }
    }
}
