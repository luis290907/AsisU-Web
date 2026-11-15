package co.edu.asisu.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;

@Configuration(proxyBeanMethods = false)
class DataSourceConfiguration {

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.hikari")
    HikariDataSource dataSource(DataSourceProperties properties, Environment environment) {
        return buildDataSource(properties, environment.getProperty("DATABASE_URL"));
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
        }

        return builder.build();
    }
}
