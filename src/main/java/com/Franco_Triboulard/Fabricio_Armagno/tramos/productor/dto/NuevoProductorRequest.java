package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.NuevoUsuarioRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Alta de un productor: siempre se crea con su usuario (nombre, apellido, email y contraseña van en "usuario").
 * No lleva tallerId: el taller sale del JWT del ADMIN que lo crea.
 */
public record NuevoProductorRequest(
        @NotNull(message = "Los datos de acceso son obligatorios")
        @Valid
        NuevoUsuarioRequest usuario,

        @NotBlank(message = "La matrícula es obligatoria")
        @Size(max = 80, message = "La matrícula no puede superar los 80 caracteres")
        String nroMatricula,

        @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
        String telefono
) {
}
