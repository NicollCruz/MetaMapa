package ar.edu.utn.frba.dds.repositories.agregador;

import ar.edu.utn.frba.dds.agregador_entities.hechos.ModificacionHecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IModificacionRepository extends JpaRepository<ModificacionHecho, Long> {
}
