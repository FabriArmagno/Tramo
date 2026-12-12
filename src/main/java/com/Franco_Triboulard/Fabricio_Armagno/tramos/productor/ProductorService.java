package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper.ProductorMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProductorService {
    private final ProductorRepository productorRepository;
    private final UsuarioService usuarioService;
    private final ProductorMapper productorMapper;

    public ProductorResponse crearProductor(NuevoProductorRequest nuevoProductor, Long idTaller) {
    }

    private Productor obtenerOCrear (NuevoProductorRequest req){
        String matricula = req.nroMatricula().trim().toUpperCase(Locale.ROOT);

        return productorRepository.findByNroMatricula(matricula).orElseGet(
                () -> {
                    Usuario usuario = usuarioService.crear(req.usuario(), Rol.PRODUCTOR,null);
                    return productorRepository.save(productorMapper.toEntity(req, usuario));
                }
        );
    }

}
