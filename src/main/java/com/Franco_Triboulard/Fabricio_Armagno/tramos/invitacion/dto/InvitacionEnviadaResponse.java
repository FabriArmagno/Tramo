package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.Invitacion;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.enums.EstadoInvitacion;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;

import java.time.LocalDateTime;

public record InvitacionEnviadaResponse(
        Long invitacionId,
        Long productorId,
        String productorNombre,
        String productorApellido,
        String nroMatricula,
        EstadoInvitacion estado,
        LocalDateTime creadaEn,
        LocalDateTime expiraEn,
        LocalDateTime respondidaEn
) {

    /** Productor y usuario son LAZY: llamarlo dentro de la transacción del servicio. */
    public static InvitacionEnviadaResponse de(Invitacion invitacion, LocalDateTime ahora) {
        Productor productor = invitacion.getProductor();
        Usuario usuario = productor.getUsuario();
        return new InvitacionEnviadaResponse(
                invitacion.getId(),
                productor.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                productor.getNroMatricula(),
                invitacion.estadoAl(ahora),
                invitacion.getCreadaEn(),
                invitacion.getExpiraEn(),
                invitacion.getRespondidaEn()
        );
    }
}
