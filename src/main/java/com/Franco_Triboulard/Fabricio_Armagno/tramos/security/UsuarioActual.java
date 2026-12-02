package com.Franco_Triboulard.Fabricio_Armagno.tramos.security;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

/**
 * Datos del usuario logueado, leídos SIEMPRE del JWT (regla 1 de CLAUDE.md).
 * Nunca armar esto con ids que mande el front.
 *
 * Uso en un controller:
 *   public X metodo(@AuthenticationPrincipal Jwt jwt) {
 *       UsuarioActual yo = UsuarioActual.de(jwt);
 *       Long tallerId = yo.tallerIdRequerido();
 *   }
 */
public record UsuarioActual(
        Long usuarioId,
        String email,
        Rol rol,
        Long tallerId,
        Long productorId
) {

    public static UsuarioActual de(Jwt jwt) {
        return new UsuarioActual(
                aLong(jwt.getClaim(Claims.USUARIO_ID)),
                jwt.getSubject(),
                Rol.valueOf(jwt.getClaimAsString(Claims.ROL)),
                aLong(jwt.getClaim(Claims.TALLER_ID)),
                aLong(jwt.getClaim(Claims.PRODUCTOR_ID))
        );
    }

    /** Para endpoints del taller: si el usuario no tiene taller (SUPER_ADMIN), 403. */
    public Long tallerIdRequerido() {
        if (tallerId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario no pertenece a un taller");
        }
        return tallerId;
    }

    /** Para endpoints del productor: si no es productor, 403. */
    public Long productorIdRequerido() {
        if (productorId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario no es productor");
        }
        return productorId;
    }

    private static Long aLong(Object valor) {
        return valor instanceof Number n ? n.longValue() : null;
    }
}
