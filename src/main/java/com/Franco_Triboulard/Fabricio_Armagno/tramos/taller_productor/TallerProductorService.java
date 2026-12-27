package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper.ProductorMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/** El vínculo taller–productor (la relación ya aceptada). Las invitaciones están en InvitacionService. */
@Service
@RequiredArgsConstructor
public class TallerProductorService {
    private final TallerProductorRepository tallerProductorRepository;
    private final ProductorMapper productorMapper;

    /** Para asignar un productor a un siniestro: tiene que estar ACTIVO en el taller. */
    public Productor obtenerProductorActivo(Long tallerId, Long productorId){
        if(productorId == null)return null;

        return tallerProductorRepository.findProductorActivo(tallerId, productorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "El productor no esta activo en tu taller"));
    }

    public List<ProductorResponse>obtenerProductoresPorTaller(Long tallerId){
        return productorMapper.toResponseList(
                tallerProductorRepository.findProductoresPorTallerYEstado(tallerId, EstadoVinculo.ACTIVO)
        );
    }

    public boolean estaActivo(Long tallerId, Long productorId) {
        return tallerProductorRepository.existsByTallerIdAndProductorIdAndEstadoVinculo(
                tallerId, productorId, EstadoVinculo.ACTIVO);
    }

    @Transactional
    public TallerProductor activarVinculo(Taller taller, Productor productor, LocalDateTime ahora) {
        TallerProductor vinculo = tallerProductorRepository.findByTallerIdAndProductorId(taller.getId(), productor.getId())
                .map(existente -> {
                    existente.reactivar(ahora);
                    return existente;
                })
                .orElseGet(() -> TallerProductor.activo(taller, productor, ahora));
        return tallerProductorRepository.save(vinculo);
    }
}
