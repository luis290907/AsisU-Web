package co.edu.asisu.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.beans.factory.annotation.Value;

@Configuration(proxyBeanMethods = false)
class DataSourceConfiguration {

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.hikari")
    HikariDataSource dataSource(DataSourceProperties properties,
            @Value("${DATABASE_URL:}") String railwayUrl) {
        return buildDataSource(properties, railwayUrl);
    }

    static HikariDataSource buildDataSource(DataSourceProperties properties, String railwayUrl) {
        DataSourceBuilder<HikariDataSource> builder = properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class);

        if (railwayUrl != null && !railwayUrl.isBlank()) {
            RailwayDatabaseUrl connection = RailwayDatabaseUrl.parse(railwayUrl);
            builder.url(connection.jdbcUrl())
                    .username(connection.username())
                    .password(connection.password())
                    .driverClassName("org.postgresql.Driver");
        } else {
            validarUrlLocal(properties.getUrl());
        }

        return builder.build();
    }

    private static void validarUrlLocal(String url) {
        if (url == null || !url.startsWith("jdbc:postgresql:")) {
            return;
        }

        try {
            java.net.URI uri = new java.net.URI(url.substring("jdbc:".length()));
            String path = uri.getRawPath();
            if (!"postgresql".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null || uri.getHost().isBlank()
                    || path == null || path.length() < 2 || !path.startsWith("/")) {
                throw urlLocalInvalida();
            }
        } catch (java.net.URISyntaxException exception) {
            throw urlLocalInvalida();
        }
    }

    private static IllegalStateException urlLocalInvalida() {
        return new IllegalStateException(
                "La URL local de PostgreSQL está incompleta. Configure DATABASE_URL o revise ASISU_DB_URL.");
    }
}
