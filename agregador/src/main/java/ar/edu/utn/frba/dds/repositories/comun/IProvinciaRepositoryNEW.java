package ar.edu.utn.frba.dds.repositories.comun;

import ar.edu.utn.frba.dds.usuarios_entities.ubicaciones.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IProvinciaRepositoryNEW extends JpaRepository<Provincia, Long> {
    Provincia findProvinciaByNombre (String nombre);
}
