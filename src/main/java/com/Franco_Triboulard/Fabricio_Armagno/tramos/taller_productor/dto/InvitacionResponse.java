package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.enums.EstadoInvitacion;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.Invitacion;

import java.time.LocalDateTime;

/**
 * La invitación vista por el PRODUCTOR: le importa qué taller lo invitó (él ya sabe quién es).
 * Con invitacionId responde (aceptar / rechazar). Del lado del ADMIN se usa ProductorInvitadoResponse.
 */
public record InvitacionResponse(
        Long invitacionId,
        Long tallerId,
        String tallerNombre,
        EstadoInvitacion estado,
        LocalDateTime creadaEn,
        LocalDateTime expiraEn,
        LocalDateTime respondidaEn
) {

    /** El taller es LAZY: llamarlo dentro de la transacción del servicio. */
    public static InvitacionResponse de(Invitacion invitacion) {
        return new InvitacionResponse(
                invitacion.getId(),
                invitacion.getTaller().getId(),
                invitacion.getTaller().getNombre(),
                invitacion.getEstado(),
                invitacion.getCreadaEn(),
                invitacion.getExpiraEn(),
                invitacion.getRespondidaEn()
        );
    }
}
