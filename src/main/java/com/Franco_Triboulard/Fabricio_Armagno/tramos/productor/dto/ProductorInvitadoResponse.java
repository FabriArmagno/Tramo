package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;

import java.time.LocalDateTime;

/**
 * Respuesta del alta de productor.
 * - estadoVinculo: siempre INVITADO al crearse; pasa a ACTIVO cuando el productor acepta.
 * Si el productor ya existía (misma matrícula), el nombre, email y contraseña enviados se ignoran.
 */
public record ProductorInvitadoResponse(
        ProductorResponse productor,
        EstadoVinculo estadoVinculo,
        LocalDateTime invitadoEn,
        boolean empty) {
}
