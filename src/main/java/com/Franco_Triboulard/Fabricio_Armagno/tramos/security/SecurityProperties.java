package com.Franco_Triboulard.Fabricio_Armagno.tramos.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

/**
 * Configuración de seguridad (prefijo "tramos.security" en application.properties).
 * El secreto del JWT sale siempre de una variable de entorno.
 */
@ConfigurationProperties(prefix = "tramos.security")
public record SecurityProperties(
        String jwtSecret,
        Duration tokenDuracion,
        List<String> corsOrigins,
        boolean cookieSecure,
        String cookieSameSite
) {
    public static final String COOKIE_TOKEN = "token";

    public SecurityProperties {
        if (jwtSecret == null || jwtSecret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "Falta la variable de entorno JWT_SECRET o tiene menos de 32 caracteres");
        }
        if (tokenDuracion == null) tokenDuracion = Duration.ofHours(8);
        if (corsOrigins == null) corsOrigins = List.of();
        if (cookieSameSite == null) cookieSameSite = "Strict";
    }
}
