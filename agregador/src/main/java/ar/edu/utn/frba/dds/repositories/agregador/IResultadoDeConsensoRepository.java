package ar.edu.utn.frba.dds.repositories.agregador;

import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.ResultadoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.TipoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface IResultadoDeConsensoRepository extends JpaRepository<ResultadoDeConsenso,Long> {

    @Query("SELECT r.hecho FROM ResultadoDeConsenso r WHERE r.tipoDeConsenso = :tipo")
    List<Hecho> findByTipo(@Param("tipo") TipoDeConsenso tipo);

   // boolean existsByHechoAndTipoDeConsensoAndConsensuadoTrue (Hecho h, TipoDeConsenso tipo);

    @Query(" SELECT r.hecho FROM ResultadoDeConsenso r WHERE  r.tipoDeConsenso = :tipo AND r.hecho IN :hechos ")
    List<Hecho> findHechosConsensuados(List<Hecho> hechos, TipoDeConsenso tipo);

    @Transactional
    @Modifying
    @Query("DELETE FROM ResultadoDeConsenso r WHERE r.tipoDeConsenso = :tipo")
    void deleteByTipoDeConsenso(@Param("tipo") TipoDeConsenso tipo);
}
