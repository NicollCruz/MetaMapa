package ar.edu.utn.frba.dds.repositories;

import ar.edu.utn.frba.dds.models.entities.fuentesURL.Fuente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IFuenteProxyRepository extends JpaRepository<Fuente, Long> {
    Optional<Fuente> findByNombreClave(String nombreClave);
    Optional<Fuente> findByNombreClaveAndTipoFuente(String nombreClave, String tipoFuente);
}
