package com.Franco_Triboulard.Fabricio_Armagno.tramos.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;

import java.util.Arrays;
import java.util.Set;

/**
 * Le dice a Spring dónde buscar el JWT: en la cookie "token" (no en el header Authorization).
 *
 * En login, logout y activación de cuenta no se lee el token a propósito: si el navegador manda una cookie vencida,
 * Resource Server respondería 401 y el usuario no podría volver a loguearse.
 */
public class CookieTokenResolver implements BearerTokenResolver {

    static final Set<String> RUTAS_SIN_TOKEN = Set.of(
            "/auth/login", "/auth/logout", "/auth/activacion", "/auth/activacion/validar");

    @Override
    public String resolve(HttpServletRequest request) {
        if (RUTAS_SIN_TOKEN.contains(request.getServletPath()) || request.getCookies() == null) {
            return null;
        }
        return Arrays.stream(request.getCookies())
                .filter(c -> SecurityProperties.COOKIE_TOKEN.equals(c.getName()))
                .map(Cookie::getValue)
                .filter(v -> !v.isBlank())
                .findFirst()
                .orElse(null);
    }
}
