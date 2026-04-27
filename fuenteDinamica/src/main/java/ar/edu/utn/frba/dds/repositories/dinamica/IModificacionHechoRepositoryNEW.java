package ar.edu.utn.frba.dds.repositories.dinamica;

import ar.edu.utn.frba.dds.dinamica_entities.hechos.ModificacionHecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IModificacionHechoRepositoryNEW extends JpaRepository<ModificacionHecho, Long> {

    @Query("SELECT m FROM ModificacionHecho m WHERE m.estado = 'PENDIENTE'")
    List<ModificacionHecho> findByPendiente();

}
