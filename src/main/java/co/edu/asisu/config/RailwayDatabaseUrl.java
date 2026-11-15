package co.edu.asisu.config;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** Convierte DATABASE_URL de Railway a los componentes que espera pgJDBC. */
final class RailwayDatabaseUrl {

    private final String jdbcUrl;
    private final String username;
    private final String password;

    private RailwayDatabaseUrl(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    String jdbcUrl() {
        return jdbcUrl;
    }

    String username() {
        return username;
    }

    String password() {
        return password;
    }

    static RailwayDatabaseUrl parse(String value) {
        if (value == null || value.isBlank()) {
            throw invalidUrl();
        }

        final URI uri;
        try {
            uri = new URI(value.trim());
        } catch (URISyntaxException exception) {
            throw invalidUrl();
        }

        String host = uri.getHost();
        String rawPath = uri.getRawPath();
        String rawUserInfo = uri.getRawUserInfo();
        if (!"postgresql".equalsIgnoreCase(uri.getScheme())
                || host == null || host.isBlank()
                || rawPath == null || rawPath.length() < 2 || !rawPath.startsWith("/")
                || rawUserInfo == null || uri.getRawFragment() != null) {
            throw invalidUrl();
        }

        int separator = rawUserInfo.indexOf(':');
        if (separator <= 0 || separator == rawUserInfo.length() - 1) {
            throw invalidUrl();
        }

        int port = uri.getPort() == -1 ? 5432 : uri.getPort();
        if (port < 1 || port > 65535) {
            throw invalidUrl();
        }

        final String username;
        final String password;
        try {
            username = decode(rawUserInfo.substring(0, separator));
            password = decode(rawUserInfo.substring(separator + 1));
        } catch (IllegalArgumentException exception) {
            throw invalidUrl();
        }

        if (username.isBlank() || password.isEmpty()) {
            throw invalidUrl();
        }

        String jdbcHost = host.startsWith("[") ? host
                : host.contains(":") ? "[" + host + "]" : host;
        String jdbcUrl = "jdbc:postgresql://" + jdbcHost + ":" + port + rawPath;
        if (uri.getRawQuery() != null) {
            jdbcUrl += "?" + uri.getRawQuery();
        }
        return new RailwayDatabaseUrl(jdbcUrl, username, password);
    }

    private static String decode(String value) {
        // URLDecoder interpreta '+' como espacio, pero en URI user-info '+' es literal.
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    private static IllegalArgumentException invalidUrl() {
        return new IllegalArgumentException(
                "DATABASE_URL inválida; se esperaba postgresql://usuario:contraseña@host:puerto/base.");
    }
}
