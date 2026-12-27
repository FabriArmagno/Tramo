package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion;


public record AvisoInvitacionEvent(
        String email,
        String nombre,
        String tallerNombre,
        String tokenActivacion
) {
    /** Sin el token, para que no termine en un log. */
    @Override
    public String toString() {
        return "AvisoInvitacionEvent[email=" + email + ", taller=" + tallerNombre
                + ", conActivacion=" + (tokenActivacion != null) + "]";
    }
}
