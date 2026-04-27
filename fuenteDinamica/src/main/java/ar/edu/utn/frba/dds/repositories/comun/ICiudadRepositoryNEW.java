package ar.edu.utn.frba.dds.repositories.comun;

import ar.edu.utn.frba.dds.usuarios_entities.Ubicaciones.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ICiudadRepositoryNEW extends JpaRepository<Ciudad,Long> {
    // En MySQL se usa RAND() y LIMIT 1
    @Query(nativeQuery = true, value = "SELECT * FROM ciudad ORDER BY RAND() LIMIT 1")
    Optional<Ciudad> findRandom();
}
