package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto.NuevoTallerRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto.TallerResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto.TallerResumenResponse;
import org.springframework.stereotype.Component;

@Component
public class TallerMapper {

    public TallerResponse toResponse(Taller t) {
        if (t == null) {
            return null;
        }
        return new TallerResponse(t.getId(), t.getNombre(), t.isActivo());
    }

    public TallerResumenResponse toResumenResponse(Taller t){
        if (t == null) {
            return null;
        }

        return new TallerResumenResponse(t.getId(), t.getNombre());
    }

    /** El admin del taller lo crea el servicio (UsuarioService); acá solo los datos propios del taller. */
    public Taller toEntity(NuevoTallerRequest r) {
        Taller taller = new Taller();
        taller.setNombre(r.nombre().trim());
        taller.setActivo(true);
        taller.setDireccion(r.direccion().trim());
        return taller;
    }
}
