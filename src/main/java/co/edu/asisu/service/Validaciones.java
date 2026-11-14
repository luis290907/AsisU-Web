package co.edu.asisu.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;

final class Validaciones {
    private Validaciones() { }

    static String obligatorio(String valor, String etiqueta, int maximo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ReglaNegocioException(etiqueta + " es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new ReglaNegocioException(etiqueta + " supera el máximo de " + maximo + " caracteres.");
        }
        return limpio;
    }

    static String codigo(String valor, String etiqueta) {
        return obligatorio(valor, etiqueta, 40);
    }

    static String correo(String valor) {
        String limpio = obligatorio(valor, "El correo", 254).toLowerCase(Locale.ROOT);
        if (!limpio.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ReglaNegocioException("El correo no tiene un formato válido.");
        }
        return limpio;
    }

    static void contrasena(String valor) {
        if (valor == null || valor.length() < 8
                || valor.chars().noneMatch(Character::isLetter)
                || valor.chars().noneMatch(Character::isDigit)) {
            throw new ReglaNegocioException(
                    "La contraseña debe tener al menos 8 caracteres, una letra y un número.");
        }
    }

    static LocalDate fecha(String valor, String etiqueta) {
        try {
            return LocalDate.parse(obligatorio(valor, etiqueta, 10));
        } catch (DateTimeParseException ex) {
            throw new ReglaNegocioException(etiqueta + " debe usar el formato AAAA-MM-DD.");
        }
    }

    static LocalTime hora(String valor, String etiqueta) {
        try {
            return LocalTime.parse(obligatorio(valor, etiqueta, 8));
        } catch (DateTimeParseException ex) {
            throw new ReglaNegocioException(etiqueta + " debe usar el formato HH:mm o HH:mm:ss.");
        }
    }

    static String estadoAsistencia(String valor) {
        if (valor == null) throw new ReglaNegocioException("El estado de asistencia es obligatorio.");
        return switch (valor.trim().toLowerCase(Locale.ROOT)) {
            case "presente" -> "Presente";
            case "ausente" -> "Ausente";
            case "tarde" -> "Tarde";
            default -> throw new ReglaNegocioException("El estado debe ser Presente, Ausente o Tarde.");
        };
    }
}
