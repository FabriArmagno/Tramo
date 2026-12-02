package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;

public record TallerResponse(Long id, String nombre, boolean activo) {
    public static TallerResponse de(Taller t) {
        return new TallerResponse(t.getId(), t.getNombre(), t.isActivo());
    }
}
