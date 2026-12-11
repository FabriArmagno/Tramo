package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

/** Nombre, apellido y email salen del Usuario del productor; matrícula y teléfono, del Productor. */
public record ProductorResponse(
        Long id,
        String nombre,
        String apellido,
        String email,
        String nroMatricula,
        String telefono
) {
}
