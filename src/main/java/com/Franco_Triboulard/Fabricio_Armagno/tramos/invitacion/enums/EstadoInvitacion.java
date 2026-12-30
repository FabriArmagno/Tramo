package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.enums;

/**
 * Estado de una invitación de un taller a un productor.
 * Solo PENDIENTE se puede responder; los otros tres son finales.
 */
public enum EstadoInvitacion {
    PENDIENTE,
    ACEPTADA,
    RECHAZADA,
    VENCIDA
}
