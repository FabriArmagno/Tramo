package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Alta de un siniestro a partir del aviso de la compañía.
 * No lleva tallerId (sale del JWT) ni estado (se calcula, no se edita).
 * El productorId es opcional; el servicio tiene que verificar que ese productor trabaje con el taller.
 */
public record NuevoSiniestroRequest(
        @NotBlank(message = "El número de siniestro es obligatorio")
        @Size(max = 50, message = "El número de siniestro no puede superar los 50 caracteres")
        String numeroSiniestro,

        @NotBlank(message = "La compañía es obligatoria")
        @Size(max = 80, message = "La compañía no puede superar los 80 caracteres")
        String compania,

        @NotNull(message = "La fecha del siniestro es obligatoria")
        @PastOrPresent(message = "La fecha del siniestro no puede ser futura")
        LocalDate fechaSiniestro,

        @NotBlank(message = "El nombre del asegurado es obligatorio")
        @Size(max = 120, message = "El nombre del asegurado no puede superar los 120 caracteres")
        String asegurado,

        @Size(max = 30, message = "El teléfono del asegurado no puede superar los 30 caracteres")
        String telefonoAsegurado,

        @Size(max = 2000, message = "Los daños declarados no pueden superar los 2000 caracteres")
        String daniosDeclarados,

        @Size(max = 50, message = "El número de póliza no puede superar los 50 caracteres")
        String nroPoliza,

        @NotNull(message = "El siniestro tiene que tener un vehículo asociado")
        Long vehiculoId,

        Long productorId
) {
}
