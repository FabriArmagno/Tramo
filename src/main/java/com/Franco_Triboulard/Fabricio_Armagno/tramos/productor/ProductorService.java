package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.TallerRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductorService {

    private final ProductorRepository productorRepository;
    private final TallerRepository tallerRepository;
    private final UsuarioService usuarioService;

    /** Crea el productor y su usuario de acceso dentro del taller indicado (que sale del JWT). */
    @Transactional
    public ProductorResponse crear(Long tallerId, NuevoProductorRequest request) {
        Productor productor = new Productor();
        productor.setNombre(request.usuario().nombre().trim());
        productor.setApellido(request.usuario().apellido().trim());
        productor.setTelefono(request.telefono());
        productor.setTaller(tallerRepository.getReferenceById(tallerId));
        productor = productorRepository.save(productor);

        usuarioService.crear(request.usuario(), Rol.PRODUCTOR, productor.getTaller(), productor);
        return ProductorResponse.de(productor);
    }

    @Transactional(readOnly = true)
    public List<ProductorResponse> listar(Long tallerId) {
        return productorRepository.findByTallerIdOrderByApellidoAscNombreAsc(tallerId).stream()
                .map(ProductorResponse::de)
                .toList();
    }
}
