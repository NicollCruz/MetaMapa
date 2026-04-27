package ar.edu.utn.frba.dds.repositories.dinamica;

import ar.edu.utn.frba.dds.dinamica_entities.hechos.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IFuenteDinamicaRepositoryNEW extends JpaRepository<Hecho, Long> {
    List<Hecho> findByAceptadaFalse();
    List<Hecho> findByAceptadaTrue();
    List<Hecho> findByPropietarioId(Long propietarioId);
}
