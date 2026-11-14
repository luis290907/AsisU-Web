package co.edu.asisu.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Registra el resultado de las migraciones cuando Flyway terminó correctamente. */
@Component
public class FlywayEstadoArranque implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(FlywayEstadoArranque.class);

    private final ObjectProvider<Flyway> flywayProvider;

    public FlywayEstadoArranque(ObjectProvider<Flyway> flywayProvider) {
        this.flywayProvider = flywayProvider;
    }

    @Override
    public void run(ApplicationArguments args) {
        Flyway flyway = flywayProvider.getIfAvailable();
        if (flyway == null) return;

        MigrationInfoService informacion = flyway.info();
        MigrationInfo actual = informacion.current();
        MigrationInfo[] pendientes = informacion.pending();

        LOGGER.info("Flyway arrancó. Esquemas configurados: {}; versión actual: {}; pendientes: {}",
                String.join(",", flyway.getConfiguration().getSchemas()),
                actual == null ? "ninguna" : actual.getVersion(), pendientes.length);

        for (MigrationInfo migracion : informacion.all()) {
            LOGGER.info("Flyway migración: versión={}, descripción={}, estado={}, archivo={}",
                    migracion.getVersion(), migracion.getDescription(), migracion.getState(),
                    migracion.getScript());
        }
    }
}
