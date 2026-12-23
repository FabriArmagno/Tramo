package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.ProductorRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper.ProductorMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.TallerService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.dto.InvitacionResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TallerProductorService {
    private final TallerProductorRepository tallerProductorRepository;
    private final TallerService tallerService;
    private final ProductorMapper productorMapper;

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

    /**
     * Invita al productor al taller: el vínculo queda INVITADO hasta que el productor lo acepte.
     * - Sin vínculo previo: se crea.
     * - DESVINCULADO o RECHAZADO: se reutiliza la fila y se lo vuelve a invitar (tiene que aceptar de nuevo).
     * - INVITADO o ACTIVO: 409.
     */
    @Transactional
    public TallerProductor vincular(Long tallerId, Productor productor){
        TallerProductor vinculo = tallerProductorRepository.findByTallerIdAndProductorId(tallerId, productor.getId())
                .orElseGet(TallerProductor::new);

        if (vinculo.getId() != null) {
            switch (vinculo.getEstadoVinculo()) {
                case INVITADO -> throw new ResponseStatusException(HttpStatus.CONFLICT, "El productor ya tiene una invitación pendiente");
                case ACTIVO -> throw new ResponseStatusException(HttpStatus.CONFLICT, "El productor ya está vinculado a tu taller");
                case DESVINCULADO -> {}
                case RECHAZADO -> {}
            }
        } else {
            vinculo.setTaller(tallerService.referencia(tallerId));
            vinculo.setProductor(productor);
        }

        vinculo.setEstadoVinculo(EstadoVinculo.INVITADO);
        vinculo.setInvitadoEn(LocalDateTime.now());
        vinculo.setActivadoEn(null); // se completa cuando el productor acepta la invitación
        vinculo.setDesvinculadoEn(null);
        vinculo.setRechazadoEn(null);
        return tallerProductorRepository.save(vinculo);
    }

    // ---------- Lado del PRODUCTOR ----------
    // El productorId llega siempre del JWT. El tallerId solo elige cuál de SUS invitaciones responde:
    // como la búsqueda usa los dos, nunca se llega a la fila de otro productor.

    /** Invitaciones que el productor todavía no respondió, la más nueva primero. */
    @Transactional
    public List<InvitacionResponse> invitacionesPendientes(Long productorId) {
        return tallerProductorRepository
                .findByProductorIdAndEstadoVinculoOrderByInvitadoEnDesc(productorId, EstadoVinculo.INVITADO)
                .stream()
                .map(InvitacionResponse::de)
                .toList();
    }

    @Transactional
    public InvitacionResponse aceptarInvitacion(Long tallerId, Long productorId) {
        TallerProductor vinculo = buscarVinculo(tallerId, productorId);
        vinculo.aceptar();
        return InvitacionResponse.de(tallerProductorRepository.save(vinculo));
    }

    @Transactional
    public InvitacionResponse rechazarInvitacion(Long tallerId, Long productorId) {
        TallerProductor vinculo = buscarVinculo(tallerId, productorId);
        vinculo.rechazar();
        return InvitacionResponse.de(tallerProductorRepository.save(vinculo));
    }

    private TallerProductor buscarVinculo(Long tallerId, Long productorId) {
        return tallerProductorRepository.findByTallerIdAndProductorId(tallerId, productorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No tenés una invitación de ese taller"));
    }
}
