package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.NuevoUsuarioRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Alta de un productor: siempre se crea con su usuario. No lleva contraseña: la elige él con el link del mail.
 * No lleva tallerId: el taller sale del JWT del ADMIN que lo crea.
 */
public record NuevoProductorRequest(
        @NotBlank @Size(max = 80) String nombre,
        @NotBlank @Size(max = 80) String apellido,
        @NotBlank @Email @Size(max = 160) String email,
        @NotBlank @Size(max = 80) String nroMatricula,
        @Size(max = 30) String telefono
) {}
