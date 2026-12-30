package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.dto;

import jakarta.validation.constraints.NotNull;

/**
 * El ADMIN invita a un productor que ya existe (lo encontró con GET /productor/buscar).
 * No lleva tallerId: el taller sale del JWT del ADMIN.
 */
public record InvitarProductorRequest(
        @NotNull(message = "El productor es obligatorio")
        Long productorId
) {
}
