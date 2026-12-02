package com.Franco_Triboulard.Fabricio_Armagno.tramos.auth.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;

/** Lo que el front necesita saber del usuario logueado. El token NO va acá: viaja en la cookie. */
public record UsuarioLogueadoResponse(
        Long id,
        String nombre,
        String apellido,
        String email,
        Rol rol,
        Long tallerId,
        String tallerNombre,
        Long productorId
) {
    public static UsuarioLogueadoResponse de(Usuario u) {
        return new UsuarioLogueadoResponse(
                u.getId(),
                u.getNombre(),
                u.getApellido(),
                u.getEmail(),
                u.getRol(),
                u.getTaller() != null ? u.getTaller().getId() : null,
                u.getTaller() != null ? u.getTaller().getNombre() : null,
                u.getProductor() != null ? u.getProductor().getId() : null
        );
    }
}
