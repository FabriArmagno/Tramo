package com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VehiculoService {
    private final VehiculoRepository vehiculoRepository;

    public Vehiculo obtenerOCrear(Taller taller, String marca, String modelo, String patente, Integer anio) {
        String p = normalizarPatente(patente);

        return vehiculoRepository.findByTallerIdAndPatente(taller.getId(), p)
                .orElseGet(()->{
                    Vehiculo v = new Vehiculo();
                    v.setAnio(anio);
                    v.setTaller(taller);
                    v.setPatente(p);
                    v.setMarca(marca);
                    v.setModelo(modelo);

                    return vehiculoRepository.save(v);
                });
    }

    private String normalizarPatente(String patente) {
        return patente.replaceAll("\\s+", "").toUpperCase();
    }
}
