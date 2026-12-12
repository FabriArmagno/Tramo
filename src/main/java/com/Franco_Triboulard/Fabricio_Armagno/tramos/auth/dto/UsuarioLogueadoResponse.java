package com.Franco_Triboulard.Fabricio_Armagno.tramos.auth.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;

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
}
