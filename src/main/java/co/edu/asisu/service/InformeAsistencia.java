package co.edu.asisu.service;

import java.util.List;

public record InformeAsistencia(
        String tipo,
        String codigo,
        String nombre,
        ResumenAsistencia resumen,
        List<RegistroAsistenciaResumen> registros) {
    public InformeAsistencia {
        registros = List.copyOf(registros);
    }
}
