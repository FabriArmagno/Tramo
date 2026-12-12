package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;

import java.time.LocalDateTime;

/**
 * Respuesta del alta de productor.
 * - estadoVinculo: siempre INVITADO al crearse; pasa a ACTIVO cuando el productor acepta.
 * - cuentaNueva: true si se creó el usuario con los datos enviados; false si el productor ya existía
 *   (en ese caso el nombre, email y contraseña enviados se ignoraron).
 */
public record ProductorInvitadoResponse(
        ProductorResponse productor,
        EstadoVinculo estadoVinculo,
        LocalDateTime invitadoEn,
        boolean cuentaNueva
) {
}
