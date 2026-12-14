package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.TallerProductor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;

import java.time.LocalDateTime;

/**
 * La invitación vista por el PRODUCTOR: le importa qué taller lo invitó (él ya sabe quién es).
 * Del lado del ADMIN se usa ProductorInvitadoResponse, que muestra al productor.
 */
public record InvitacionResponse(
        Long tallerId,
        String tallerNombre,
        EstadoVinculo estadoVinculo,
        LocalDateTime invitadoEn,
        LocalDateTime activadoEn,
        LocalDateTime rechazadoEn
) {

    /** El taller es LAZY: llamarlo dentro de la transacción del servicio. */
    public static InvitacionResponse de(TallerProductor vinculo) {
        return new InvitacionResponse(
                vinculo.getTaller().getId(),
                vinculo.getTaller().getNombre(),
                vinculo.getEstadoVinculo(),
                vinculo.getInvitadoEn(),
                vinculo.getActivadoEn(),
                vinculo.getRechazadoEn()
        );
    }
}
