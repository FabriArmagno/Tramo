package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.ProductorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SiniestroService {

    private final SiniestroRepository siniestroRepository;
    private final ProductorRepository productorRepository;

/*public SiniestroResponse nuevoSiniestro(NuevoSiniestroRequest nuevoSiniestroRequest) {
        if(nuevoSiniestroRequest.productorId()!=null) {

        }
    }*/
}
