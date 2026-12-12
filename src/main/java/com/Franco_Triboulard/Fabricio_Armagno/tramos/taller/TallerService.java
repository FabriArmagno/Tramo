package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto.NuevoTallerRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto.TallerResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.mapper.TallerMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TallerService {

    private final TallerRepository tallerRepository;
    private final UsuarioService usuarioService;
    private final TallerMapper tallerMapper;

    @Transactional
    public TallerResponse crear(NuevoTallerRequest request) {
        Taller taller = tallerRepository.save(tallerMapper.toEntity(request));

        usuarioService.crear(request.admin(), Rol.ADMIN, taller);
        return tallerMapper.toResponse(taller);
    }

    @Transactional(readOnly = true)
    public List<TallerResponse> listar() {
        return tallerRepository.findAll(Sort.by("nombre")).stream().map(tallerMapper::toResponse).toList();
    }

    public Taller referencia(Long tallerId) {
        return tallerRepository.getReferenceById(tallerId);
    }
}
