package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

/**
 * Resultado de buscar un productor por matrícula (vista del ADMIN de cualquier taller).
 * Lleva lo justo para que el ADMIN confirme que es la persona correcta antes de invitarla:
 * sin email ni teléfono, porque todavía no trabaja con ese taller.
 */
public record ProductorEncontradoResponse(
        Long id,
        String nombre,
        String apellido,
        String nroMatricula
) {
}
