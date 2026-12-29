package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.compania.Compania;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.Movimiento;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.Presupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.TrabajoAparte;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.Turno;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.Vehiculo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "siniestro",
        uniqueConstraints = @UniqueConstraint(name = "uk_siniestro_taller_compania_nro",
                columnNames = {"taller_id", "compania_id", "nro_siniestro"}))
@Getter
@Setter
@NoArgsConstructor
public class Siniestro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "taller_id", nullable = false)
    private Taller taller;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compania_id", nullable = false)
    private Compania compania;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "productor_id")
    private Productor productor;

    @Column(name = "nro_siniestro", nullable = false, length = 30)
    private String nroSiniestro;

    @Column(name = "fecha_siniestro")
    private LocalDate fechaSiniestro;

    @Column(length = 40)
    private String nroPoliza;

    @Column(name = "danios_declarados", length = 500)
    private String daniosDeclarados;

    // Datos del asegurado al momento del siniestro
    @Column(name = "asegurado_nombre", nullable = false, length = 120)
    private String aseguradoNombre;

    @Column(name = "asegurado_telefono", length = 30)
    private String aseguradoTelefono;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_actual", nullable = false, length = 30)
    private EstadoSiniestro estadoActual;

    @Column(name = "fuera_del_taller", nullable = false)
    private boolean fueraDelTaller;

    // Se cargan al pasar a ESPERANDO_REPUESTOS
    @Column(name = "llegada_estimada_repuestos")
    private LocalDate llegadaEstimadaRepuestos;

    @Column(name = "proveedor_repuestos", length = 120)
    private String proveedorRepuestos;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime fechaCreacion;

    @OneToMany(mappedBy = "siniestro", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaHora DESC")
    private List<Movimiento> movimientos = new ArrayList<>();

    @OneToMany(mappedBy = "siniestro", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Turno> turnos = new ArrayList<>();

    @OneToMany(mappedBy = "siniestro", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TrabajoAparte> trabajosAparte = new ArrayList<>();

    @OneToMany(mappedBy = "siniestro", cascade =  CascadeType.ALL, orphanRemoval = true)
    private List<Presupuesto> presupuestos = new ArrayList<>();

    /*@OneToOne(mappedBy = "siniestro", cascade = CascadeType.ALL, orphanRemoval = true)
    private MailOrigen mailOrigen;*/

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = LocalDateTime.now();
    }

    public void agregarMovimiento(Movimiento m){
        movimientos.add(m);
        m.setSiniestro(this);
    }

    public void agregarTurno(Turno t){
        turnos.add(t);
        t.setSiniestro(this);
    }

    public void agregarTrabajoAparte(TrabajoAparte t){
        trabajosAparte.add(t);
        t.setSiniestro(this);
    }

    public void agregarPresupuesto(Presupuesto p){
        presupuestos.add(p);
        p.setSiniestro(this);
    }
}
