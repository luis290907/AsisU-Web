package co.edu.asisu.service;

import java.util.Collection;
import java.util.Locale;
import co.edu.asisu.model.Asistencia;

public record ResumenAsistencia(
        int totalRegistros,
        int presentes,
        int ausentes,
        int tardanzas,
        int pendientes,
        int registrosEvaluados,
        double porcentajeAsistencia,
        double porcentajeFallas) {

    public static ResumenAsistencia calcular(Collection<Asistencia> asistencias) {
        java.util.ArrayList<String> estados = new java.util.ArrayList<>();
        for (Asistencia asistencia : asistencias) {
            if (asistencia != null) estados.add(asistencia.getEstado());
        }
        return calcularEstados(estados);
    }

    public static ResumenAsistencia calcularEstados(Collection<String> estados) {
        int presentes = 0, ausentes = 0, tarde = 0, pendientes = 0, total = 0;
        for (String valor : estados) {
            total++;
            String estado = valor == null ? "" : valor.toLowerCase(Locale.ROOT);
            switch (estado) {
                case "presente" -> presentes++;
                case "ausente" -> ausentes++;
                case "tarde" -> tarde++;
                case "pendiente", "" -> pendientes++;
                default -> throw new ReglaNegocioException("Se encontró un estado de asistencia no reconocido.");
            }
        }
        int evaluados = presentes + ausentes + tarde;
        double asistencia = evaluados == 0 ? 0 : (presentes + tarde) * 100.0 / evaluados;
        double fallas = evaluados == 0 ? 0 : ausentes * 100.0 / evaluados;
        return new ResumenAsistencia(total, presentes, ausentes, tarde, pendientes,
                evaluados, asistencia, fallas);
    }
}
