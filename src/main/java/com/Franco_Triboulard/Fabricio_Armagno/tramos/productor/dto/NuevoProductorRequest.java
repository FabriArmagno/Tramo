package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.NuevoUsuarioRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** No lleva tallerId: el taller sale del JWT del ADMIN que lo crea. */
public record NuevoProductorRequest(
        @NotNull @Valid NuevoUsuarioRequest usuario,
        @Size(max = 30) String telefono
) {
}
