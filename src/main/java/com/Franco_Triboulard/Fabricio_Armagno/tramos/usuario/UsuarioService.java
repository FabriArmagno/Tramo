package com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Usuario crear(NuevoUsuarioRequest datos, Rol rol, Taller taller) {
        Usuario usuario = nuevoUsuario(datos.nombre(), datos.apellido(), datos.email(), rol, taller);
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario crearSinPassword(String nombre, String apellido, String email, Rol rol) {
        Usuario usuario = nuevoUsuario(nombre, apellido, email, rol, null);
        usuario.setPassword(null);
        return usuarioRepository.save(usuario);
    }


    @Transactional
    public Usuario activar(Usuario usuario, String password) {
        if (!usuario.isPendienteDeActivacion()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta ya está activada");
        }
        usuario.setPassword(passwordEncoder.encode(password));
        return usuarioRepository.save(usuario);
    }

    /** Solo mientras la cuenta está pendiente: una vez activada, el email es de su dueño. */
    @Transactional
    public Usuario corregirEmail(Usuario usuario, String email) {
        if (!usuario.isPendienteDeActivacion()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta ya está activada: el email no se puede cambiar");
        }
        String emailNormalizado = normalizarEmail(email);
        if (!emailNormalizado.equals(usuario.getEmail())) {
            exigirEmailLibre(emailNormalizado);
            usuario.setEmail(emailNormalizado);
        }
        return usuarioRepository.save(usuario);
    }

    public Usuario referencia(Long usuarioId) {
        return usuarioRepository.getReferenceById(usuarioId);
    }

    /** Datos comunes a todas las altas. El email se normaliza y tiene que ser único (409 si ya existe). */
    private Usuario nuevoUsuario(String nombre, String apellido, String email, Rol rol, Taller taller) {
        String emailNormalizado = normalizarEmail(email);
        exigirEmailLibre(emailNormalizado);

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setApellido(apellido.trim());
        usuario.setEmail(emailNormalizado);
        usuario.setRol(rol);
        usuario.setActivo(true);
        usuario.setTaller(taller);
        return usuario;
    }

    private void exigirEmailLibre(String emailNormalizado) {
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email");
        }
    }

    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
