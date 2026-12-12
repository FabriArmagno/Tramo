package com.Franco_Triboulard.Fabricio_Armagno.tramos.auth.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.auth.dto.UsuarioLogueadoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    /** Taller y productor son relaciones: llamarlo dentro de la transacción del servicio. */
    public UsuarioLogueadoResponse toUsuarioLogueado(Usuario u) {
        if (u == null) {
            return null;
        }
        Taller taller = u.getTaller();
        return new UsuarioLogueadoResponse(
                u.getId(),
                u.getNombre(),
                u.getApellido(),
                u.getEmail(),
                u.getRol(),
                taller != null ? taller.getId() : null,
                taller != null ? taller.getNombre() : null,
                u.getProductor() != null ? u.getProductor().getId() : null
        );
    }
}
