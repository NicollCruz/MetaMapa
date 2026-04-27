package ar.edu.utn.frba.dds.repositories.agregador;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Fuente;
import ar.edu.utn.frba.dds.agregador_entities.hechos.FuenteData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IFuenteRepository extends JpaRepository<FuenteData, Long> {
    Optional<FuenteData> findByFuenteOrigen(Fuente fuente);

    Optional<Object> findByFuenteOrigenAndNombreFuente(Fuente tipo, String nombre);
}
