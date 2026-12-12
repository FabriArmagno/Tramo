package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.ProductorRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TallerProductorService {
    private final TallerProductorRepository tallerProductorRepository;
    private final ProductorRepository productorRepository;

    public Productor obtenerProductorActivo(Long tallerId, Long productorId){
        if(productorId == null){
            return null;
        }

        boolean activo = tallerProductorRepository.existsByTallerIdAndProductorIdAndEstadoVinculo(
                tallerId, productorId, EstadoVinculo.ACTIVO);

        if(!activo){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El productor no esta activado en tu taller");
        }

        return productorRepository.getReferenceById(productorId);
    }
}
