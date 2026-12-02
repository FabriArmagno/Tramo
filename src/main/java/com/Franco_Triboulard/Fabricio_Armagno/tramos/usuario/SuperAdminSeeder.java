package com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Crea el primer SUPER_ADMIN al arrancar, con los datos de las variables de entorno
 * SUPERADMIN_EMAIL y SUPERADMIN_PASSWORD. Si ya existe un SUPER_ADMIN, no hace nada.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SuperAdminSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    @Value("${tramos.superadmin.email:}")
    private String email;

    @Value("${tramos.superadmin.password:}")
    private String password;

    @Override
    public void run(String... args) {
        if (usuarioRepository.existsByRol(Rol.SUPER_ADMIN)) {
            return;
        }
        if (email.isBlank() || password.length() < 8) {
            log.warn("No hay SUPER_ADMIN. Definí SUPERADMIN_EMAIL y SUPERADMIN_PASSWORD (mínimo 8 caracteres) para crearlo.");
            return;
        }
        usuarioService.crear(new NuevoUsuarioRequest("Super", "Admin", email, password), Rol.SUPER_ADMIN, null, null);
        log.info("Se creó el SUPER_ADMIN {}", UsuarioService.normalizarEmail(email));
    }
}
