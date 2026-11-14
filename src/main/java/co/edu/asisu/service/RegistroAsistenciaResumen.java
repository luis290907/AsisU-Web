package co.edu.asisu.service;

import java.time.LocalDate;

public record RegistroAsistenciaResumen(
        String codigoAsistencia,
        String codigoEstudiante,
        String nombreEstudiante,
        String codigoSesion,
        String asignatura,
        String grupo,
        LocalDate fecha,
        String estado,
        String observacion) { }
