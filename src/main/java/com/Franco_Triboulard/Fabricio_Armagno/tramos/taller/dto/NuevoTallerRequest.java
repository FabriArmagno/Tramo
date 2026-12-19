package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.NuevoUsuarioRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** El SUPER_ADMIN crea el taller junto con su primer ADMIN (el dueño). */
public record NuevoTallerRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotNull @Valid NuevoUsuarioRequest admin,
        @NotBlank String direccion
) {
}
