package ar.edu.utn.frba.dds.repositories.comun;

import ar.edu.utn.frba.dds.usuarios_entities.ubicaciones.Ciudad;
import ar.edu.utn.frba.dds.usuarios_entities.ubicaciones.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ICiudadRepositoryNEW extends JpaRepository<Ciudad, Long> {
    Ciudad findCiudadByNombre(String nombre);

    Ciudad findCiudadByNombreAndProvinciaId(String nombre, Long provinciaId);

    List<Ciudad> findByProvinciaId(Long provinciaId);
}
