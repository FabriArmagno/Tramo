package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion.ActivacionService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorEncontradoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorInvitadoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper.ProductorMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.Invitacion;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.InvitacionService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProductorService {
    private final ProductorRepository productorRepository;
    private final UsuarioService usuarioService;
    private final ProductorMapper productorMapper;
    private final InvitacionService invitacionService;
    private final ActivacionService activacionService;

    /**
     * Primer paso del ADMIN: buscar por matrícula.
     * - Lo encuentra: el front ofrece invitarlo (POST /taller/invitaciones).
     * - 404: el front muestra el formulario para crearlo (POST /productor/crear).
     */
    @Transactional(readOnly = true)
    public ProductorEncontradoResponse buscarPorMatricula(String matricula) {
        return productorRepository.findByNroMatricula(normalizarMatricula(matricula))
                .map(productorMapper::toEncontrado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay ningún productor con esa matrícula"));
    }

    /**
     * El ADMIN da de alta un productor que NO existe en la plataforma (tallerId sale del JWT).
     * 1. Si la matrícula ya existe: 409. A un productor existente se lo invita, no se lo vuelve a crear.
     * 2. Se crea el usuario (rol PRODUCTOR, sin taller, sin contraseña) y el productor.
     * 3. Se le manda la Invitacion a este taller (vence en una semana). El vínculo nace cuando la acepta.
     * Todo en una transacción: si falla la invitación, no quedan usuario ni productor sueltos.
     */
    @Transactional
    public ProductorInvitadoResponse crearProductor(NuevoProductorRequest req, Long tallerId, Long adminUsuarioId) {
        if (productorRepository.existsByNroMatricula(normalizarMatricula(req.nroMatricula()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un productor con esa matrícula: buscalo e invitalo");
        }

        Productor productor = crear(req);
        Invitacion invitacion = invitacionService.invitar(tallerId, productor, adminUsuarioId);

        return new ProductorInvitadoResponse(
                productorMapper.toResponse(productor),
                invitacion.getId(),
                invitacion.getEstado(),
                invitacion.getExpiraEn()
        );
    }

    /**
     * Corrige el email de una cuenta que todavía no se activó. Solo el taller que la creó (403 al resto):
     * si no, otro taller podría poner su propio email y quedarse con la cuenta.
     * Anula los links ya enviados, que pueden estar en manos de otra persona, y manda uno nuevo.
     */
    @Transactional
    public ProductorResponse corregirEmail(Long productorId, String email, Long tallerId) {
        Productor productor = productorRepository.findById(productorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ese productor"));
        if (!invitacionService.creoLaCuenta(tallerId, productorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el taller que creó la cuenta puede corregir el email");
        }

        Usuario usuario = usuarioService.corregirEmail(productor.getUsuario(), email);
        activacionService.anularTokens(usuario);
        invitacionService.reenviarSiHayVigente(tallerId, productorId);
        return productorMapper.toResponse(productor);
    }

    /** Usuario primero: Productor.usuario es obligatorio. UsuarioService tira 409 si el email ya está en uso. */
    private Productor crear(NuevoProductorRequest req) {
        Usuario usuario = usuarioService.crearSinPassword(req.nombre(), req.apellido(), req.email(), Rol.PRODUCTOR);
        return productorRepository.save(productorMapper.toEntity(req, usuario));
    }

    public static String normalizarMatricula(String matricula) {
        return matricula.trim().toUpperCase(Locale.ROOT);
    }
}
