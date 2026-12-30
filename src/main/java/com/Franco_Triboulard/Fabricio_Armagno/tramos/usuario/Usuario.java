package com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Persona que entra al sistema.
 * - SUPER_ADMIN: sin taller.
 * - ADMIN / EMPLEADO: con taller.
 * - PRODUCTOR: con taller y con su Productor.
 */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String apellido;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @ToString.Exclude
    @Column(nullable = true)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(nullable = false)
    private boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taller_id")
    private Taller taller;

    @OneToOne(mappedBy = "usuario", fetch = FetchType.LAZY)
    private Productor productor;

    public boolean isPendienteDeActivacion() {
        return password == null;
    }
}
