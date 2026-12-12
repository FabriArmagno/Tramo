package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorInvitadoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper.ProductorMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.TallerProductor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.TallerProductorService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductorService {
    private final ProductorRepository productorRepository;
    private final UsuarioService usuarioService;
    private final ProductorMapper productorMapper;
    private final TallerProductorService tallerProductorService;

    /**
     * El ADMIN carga un productor en su taller (tallerId sale del JWT).
     * 1. Si la matrícula ya existe, se usa ese productor y NO se toca su usuario.
     *    Si no existe, se crea el usuario (rol PRODUCTOR, sin taller) y el productor.
     * 2. En los dos casos se lo invita al taller: el vínculo queda INVITADO hasta que acepte.
     * Todo en una transacción: si falla la invitación, no quedan usuario ni productor sueltos.
     */
    @Transactional
    public ProductorInvitadoResponse crearProductor(NuevoProductorRequest req, Long tallerId) {
        String matricula = normalizarMatricula(req.nroMatricula());

        Optional<Productor> existente = productorRepository.findByNroMatricula(matricula);
        Productor productor = existente.orElseGet(() -> crear(req));

        TallerProductor vinculo = tallerProductorService.vincular(tallerId, productor);

        return new ProductorInvitadoResponse(
                productorMapper.toResponse(productor),
                vinculo.getEstadoVinculo(),
                vinculo.getInvitadoEn(),
                existente.isEmpty()
        );
    }

    /** Usuario primero: Productor.usuario es obligatorio. UsuarioService tira 409 si el email ya está en uso. */
    private Productor crear(NuevoProductorRequest req) {
        Usuario usuario = usuarioService.crear(req.usuario(), Rol.PRODUCTOR, null);
        return productorRepository.save(productorMapper.toEntity(req, usuario));
    }

    public static String normalizarMatricula(String matricula) {
        return matricula.trim().toUpperCase(Locale.ROOT);
    }
}
