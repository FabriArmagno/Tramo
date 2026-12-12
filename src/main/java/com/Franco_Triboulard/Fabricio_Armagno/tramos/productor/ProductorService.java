package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductorService {
    private final ProductorRepository productorRepository;

    /*public ProductorResponse crearProductor(NuevoProductorRequest nuevoProductor, Long idTaller) {
        if (productorRepository.existsByNroMatricula(nuevoProductor.nroMatricula())){
            
        }

    }*/

}
