package ar.utn.ba.ddsi.autenticacion.models.repositories;

import ar.utn.ba.ddsi.autenticacion.models.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuariosRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsuario(String usuario);

    @Query("SELECT u FROM Usuario u WHERE u.activo = true")
    List<Usuario> usuariosActivos();

    @Query("SELECT u FROM Usuario u WHERE u.identificador = :id AND u.activo = true")
    Optional<Usuario> encontrarUsuarioActivo(@Param("id") Long id);
}
