package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "productor")
@Getter
@Setter
@NoArgsConstructor
public class Productor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nroMatricula;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String apellido;

    @Column(length = 30)
    private String telefono;

    @Column(nullable = false, length = 80)
    private String email;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "productor_taller",
            joinColumns = @JoinColumn(name = "productor_id"),
            inverseJoinColumns = @JoinColumn(name = "taller_id"))
    private Set<Taller> talleres = new HashSet<>();

}
