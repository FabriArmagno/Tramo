package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.enums.EstadoInvitacion;

import java.time.LocalDateTime;

/**
 * Respuesta del alta de un productor NUEVO (vista del ADMIN).
 * La cuenta queda pendiente de activación (el productor elige su contraseña) y la invitación
 * a este taller sale en la misma operación: estadoInvitacion siempre PENDIENTE, vence en expiraEn.
 */
public record ProductorInvitadoResponse(
        ProductorResponse productor,
        Long invitacionId,
        EstadoInvitacion estadoInvitacion,
        LocalDateTime expiraEn
) {
}
