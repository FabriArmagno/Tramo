package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorEncontradoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class ProductorMapper {

    /** El usuario es LAZY: llamarlo dentro de la transacción del servicio. */
    public ProductorResponse toResponse(Productor p) {
        if (p == null) {
            return null;
        }
        Usuario u = p.getUsuario();
        return new ProductorResponse(
                p.getId(),
                u.getNombre(),
                u.getApellido(),
                u.getEmail(),
                p.getNroMatricula(),
                p.getTelefono()
        );
    }

    public List<ProductorResponse> toResponseList(List<Productor> p) {
        return p.stream().map(this::toResponse).toList();
    }

    /** Para la búsqueda por matrícula. El usuario es LAZY: llamarlo dentro de la transacción del servicio. */
    public ProductorEncontradoResponse toEncontrado(Productor p) {
        Usuario u = p.getUsuario();
        return new ProductorEncontradoResponse(p.getId(), u.getNombre(), u.getApellido(), p.getNroMatricula());
    }

    /** El usuario lo crea antes el servicio (UsuarioService); acá solo se copian los datos propios del productor. */
    public Productor toEntity(NuevoProductorRequest r, Usuario usuario) {
        Productor productor = new Productor();
        productor.setUsuario(usuario);
        productor.setNroMatricula(r.nroMatricula().trim().toUpperCase(Locale.ROOT));
        productor.setTelefono(r.telefono() != null ? r.telefono().trim() : null);
        return productor;
    }
}
