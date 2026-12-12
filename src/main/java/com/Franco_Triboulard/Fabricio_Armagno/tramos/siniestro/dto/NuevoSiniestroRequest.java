package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Alta de un siniestro a partir del aviso de la compañía.
 * No lleva tallerId (sale del JWT) ni estado (se calcula, no se edita).
 * El productorId es opcional; el servicio tiene que verificar que ese productor trabaje con el taller.
 * Los tamaños máximos coinciden con las columnas de la base.
 */
public record NuevoSiniestroRequest(
        @NotBlank(message = "El número de siniestro es obligatorio")
        @Size(max = 30, message = "El número de siniestro no puede superar los 30 caracteres")
        String numeroSiniestro,

        @NotNull(message = "La compañía es obligatoria")
        Long companiaId,

        @NotNull(message = "La fecha del siniestro es obligatoria")
        @PastOrPresent(message = "La fecha del siniestro no puede ser futura")
        LocalDate fechaSiniestro,

        // 6 o 7 letras/números (ABC123 o AB123CD); se aceptan espacios porque el servicio los saca
        @NotBlank(message = "La patente es obligatoria")
        @Pattern(regexp = "^\\s*([A-Za-z0-9]\\s*){6,7}$", message = "La patente debe tener 6 o 7 letras y números")
        String patente,

        @NotBlank(message = "La marca es obligatoria")
        @Size(max = 60, message = "La marca no puede superar los 60 caracteres")
        String marca,

        @NotBlank(message = "El modelo es obligatorio")
        @Size(max = 80, message = "El modelo no puede superar los 80 caracteres")
        String modelo,

        @NotNull(message = "El año es obligatorio")
        @Min(value = 1900, message = "El año no es válido")
        @Max(value = 2100, message = "El año no es válido")
        Integer anio,

        @NotBlank(message = "El nombre del asegurado es obligatorio")
        @Size(max = 120, message = "El nombre del asegurado no puede superar los 120 caracteres")
        String nombreAsegurado,

        @Size(max = 30, message = "El teléfono del asegurado no puede superar los 30 caracteres")
        String telefonoAsegurado,

        @Size(max = 500, message = "Los daños declarados no pueden superar los 500 caracteres")
        String daniosDeclarados,

        @Size(max = 40, message = "El número de póliza no puede superar los 40 caracteres")
        String nroPoliza,

        @NotNull(message = "Indicá si el vehículo ya está en el taller")
        Boolean yaEnTaller,

        // Solo obligatorias si yaEnTaller = false (ver isIngresoValido)
        LocalDate fechaIngreso,

        LocalTime horaIngreso,

        Long productorId,

        @Size(max = 1000, message = "La observación no puede superar los 1000 caracteres")
        String observacion
) {
        @AssertTrue(message = "La fecha y hora de ingreso son obligatorias si el vehículo no está en el taller")
        public boolean isIngresoValido() {
                return Boolean.TRUE.equals(yaEnTaller) || (fechaIngreso != null && horaIngreso != null);
        }
}
