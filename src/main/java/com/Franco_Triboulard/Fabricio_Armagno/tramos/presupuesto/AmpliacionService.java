package com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.MovimientoService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.dto.ResponderAmpliacionRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.dto.SolicitarAmpliacionRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.enums.EstadoPresupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.enums.TipoPresupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.SiniestroRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.mapper.SiniestroMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** La ampliación va en paralelo a la reparación: deja movimientos, pero nunca cambia el estado del siniestro. */
@Service
@RequiredArgsConstructor
public class AmpliacionService {
    private final PresupuestoRepository presupuestoRepository;
    private final SiniestroRepository siniestroRepository;
    private final MovimientoService movimientoService;
    private final SiniestroMapper siniestroMapper;

    @Transactional
    public SiniestroDetalleResponse solicitar(Long siniestroId, SolicitarAmpliacionRequest req, Long tallerId, Long usuarioId){
        Siniestro siniestro = siniestroRepository.findByIdAndTallerId(siniestroId, tallerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Siniestro no encontrado"));

        if(siniestro.getEstadoActual() == EstadoSiniestro.ENTREGADO){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El vehículo ya fue entregado");
        }

        siniestro.agregarPresupuesto(Presupuesto.enviado(TipoPresupuesto.AMPLIACION, req.monto(), null, req.enviadoEn()));

        String detalle = req.observacion() == null || req.observacion().isBlank() ? "." : ": " + req.observacion().trim();
        return registrar(siniestro, "Ampliación solicitada" + detalle, usuarioId);
    }

    @Transactional
    public SiniestroDetalleResponse responder(Long ampliacionId, ResponderAmpliacionRequest req, Long tallerId, Long usuarioId){
        Presupuesto ampliacion = presupuestoRepository
                .findByIdAndTipoPresupuestoAndSiniestroTallerId(ampliacionId, TipoPresupuesto.AMPLIACION, tallerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ampliación no encontrada"));

        if(ampliacion.getEstadoPresupuesto() != EstadoPresupuesto.ENVIADO){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La ampliación ya fue respondida");
        }

        String texto;
        if(req.aprobada()){
            ampliacion.aprobar();
            texto = "Ampliación aprobada.";
        } else {
            ampliacion.rechazar(req.motivoRechazo());
            texto = "Ampliación rechazada: " + ampliacion.getMotivoRechazo();
        }
        return registrar(ampliacion.getSiniestro(), texto, usuarioId);
    }

    private SiniestroDetalleResponse registrar(Siniestro siniestro, String texto, Long usuarioId){
        movimientoService.nuevoMovimiento(siniestro, null, texto, usuarioId);

        // Inserta ahora para que la respuesta salga con los ids nuevos
        siniestroRepository.flush();

        return siniestroMapper.toResponseDetalle(siniestro);
    }
}
