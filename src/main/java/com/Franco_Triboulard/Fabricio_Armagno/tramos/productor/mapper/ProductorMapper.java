package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductorMapper {

    public ProductorResponse toResponse(Productor p) {
        if (p == null) {
            return null;
        }
        return new ProductorResponse(p.getId(), p.getNombre(), p.getApellido(), p.getTelefono());
    }

    public static Productor toEntity(ProductorResponse p) {
        Productor productor = new Productor();
        productor.setId(p.id());
        productor.setNombre(p.nombre());
        productor.setApellido(p.apellido());
        productor.setTelefono(p.telefono());
        return productor;
    }
}
