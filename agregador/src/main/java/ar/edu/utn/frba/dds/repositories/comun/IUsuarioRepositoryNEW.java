package ar.edu.utn.frba.dds.repositories.comun;

import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IUsuarioRepositoryNEW extends JpaRepository<Usuario,Long> {
    @Query("SELECT u FROM Usuario u WHERE u.activo = true")
    List<Usuario> usuariosActivos();

    @Query("SELECT u FROM Usuario u WHERE u.identificador = :id AND u.activo = true")
    Optional<Usuario> encontrarUsuarioActivo(@Param("id") Long id);
}
