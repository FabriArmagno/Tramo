package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.ProductorRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper.ProductorMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.NuevoSiniestroRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.mapper.SiniestroMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SiniestroService {

    private final SiniestroRepository siniestroRepository;
    private final ProductorRepository productorRepository;

//    public Siniestro save(NuevoSiniestroRequest nuevoSiniestroRequest) {
//        if (nuevoSiniestroRequest.productorId() != null) {
//            if (productorRepository.findById(nuevoSiniestroRequest.productorId()).isPresent()) {
//                Productor productor = productorRepository.findById(nuevoSiniestroRequest.productorId()).get();
//            }
//        }
//
//
//    return Siniestro;
//    }
}
