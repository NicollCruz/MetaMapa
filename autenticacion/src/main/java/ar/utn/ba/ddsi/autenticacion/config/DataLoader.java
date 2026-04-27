package ar.utn.ba.ddsi.autenticacion.config;

import ar.utn.ba.ddsi.autenticacion.models.entities.Usuario;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.ModoNavegacion;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Rol;
import ar.utn.ba.ddsi.autenticacion.models.repositories.UsuariosRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initUsuarios(UsuariosRepository usuariosRepository) {
        return args -> {
            // Verificar si ya existe un usuario con username "admin"
            if (usuariosRepository.findByUsuario("admin").isEmpty()) {
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                String passwordEncriptada = encoder.encode("12345");

                Usuario admin = new Usuario();
                admin.setNombre("Administrador");
                admin.setApellido("Principal");
                admin.setUsuario("admin");
                admin.setContrasenia(passwordEncriptada);
                admin.setRol(Rol.ADMINISTRADOR);
                admin.setEsAnonimo(false);
                admin.setFechaDeNacimiento(LocalDate.of(1999, 5, 23));
                admin.setModoNavegacion(ModoNavegacion.IRRESTRICTA);
                admin.setActivo(true);
                admin.setPermisos(List.of(Permiso.VER_HECHOS));

                usuariosRepository.save(admin);

                System.out.println("✅ Usuario de prueba creado: admin / 12345 (rol: ADMINISTRADOR)");
            } else {
                System.out.println("ℹ️ Usuario de prueba 'admin' ya existe, no se creó nuevamente.");
            }
        };
    }
}
