package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;

public record ProductorResponse(Long id, String nombre, String apellido, String telefono) {
    public static ProductorResponse de(Productor p) {
        return new ProductorResponse(p.getId(), p.getNombre(), p.getApellido(), p.getTelefono());
    }
}
