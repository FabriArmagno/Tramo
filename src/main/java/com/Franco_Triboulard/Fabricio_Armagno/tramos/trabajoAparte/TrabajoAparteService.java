package com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.MovimientoService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.SiniestroRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.mapper.SiniestroMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.dto.NuevoTrabajoAparteRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Trabajos que paga el cliente, fuera del seguro. */
@Service
@RequiredArgsConstructor
public class TrabajoAparteService {
    private final TrabajoAparteRepository trabajoAparteRepository;
    private final SiniestroRepository siniestroRepository;
    private final MovimientoService movimientoService;
    private final SiniestroMapper siniestroMapper;

    @Transactional
    public SiniestroDetalleResponse agregar(Long siniestroId, NuevoTrabajoAparteRequest req, Long tallerId, Long usuarioId){
        Siniestro siniestro = siniestroRepository.findByIdAndTallerId(siniestroId, tallerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Siniestro no encontrado"));

        TrabajoAparte trabajo = new TrabajoAparte();
        trabajo.setDescripcion(req.descripcion().trim());
        trabajo.setMonto(req.monto());
        siniestro.agregarTrabajoAparte(trabajo);

        return registrar(siniestro, "Trabajo aparte agregado: " + describir(trabajo), usuarioId);
    }

    @Transactional
    public SiniestroDetalleResponse quitar(Long trabajoId, Long tallerId, Long usuarioId){
        TrabajoAparte trabajo = trabajoAparteRepository.findByIdAndSiniestroTallerId(trabajoId, tallerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trabajo aparte no encontrado"));

        Siniestro siniestro = trabajo.getSiniestro();
        siniestro.getTrabajosAparte().removeIf(t -> t.getId().equals(trabajoId)); // orphanRemoval lo borra de la base

        return registrar(siniestro, "Trabajo aparte quitado: " + describir(trabajo), usuarioId);
    }

    private SiniestroDetalleResponse registrar(Siniestro siniestro, String texto, Long usuarioId){
        movimientoService.nuevoMovimiento(siniestro, null, texto, usuarioId);

        // Inserta ahora para que la respuesta salga con los ids nuevos
        siniestroRepository.flush();

        return siniestroMapper.toResponseDetalle(siniestro);
    }

    private static String describir(TrabajoAparte t){
        return t.getMonto() == null ? t.getDescripcion() : t.getDescripcion() + " ($ " + t.getMonto().toPlainString() + ")";
    }
}
