package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "taller_productor",
        uniqueConstraints = @UniqueConstraint(name = "uk_taller_productor", columnNames = {"taller_id", "productor_id"}))
@Data
public class TallerProductor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "taller_id", nullable = false)
    private Taller taller;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "productor_id", nullable = false)
    private Productor productor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoVinculo estadoVinculo;

    @Column(nullable = false)
    private LocalDateTime invitadoEn;

    @Column(name = "activado_en")
    private LocalDateTime activadoEn;

    @Column(name = "desvinculado_en")
    private LocalDateTime desvinculadoEn;
}
