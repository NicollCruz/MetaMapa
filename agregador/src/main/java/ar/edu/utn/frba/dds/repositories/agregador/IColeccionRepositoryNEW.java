package ar.edu.utn.frba.dds.repositories.agregador;

import ar.edu.utn.frba.dds.agregador_entities.colecciones.Coleccion;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface IColeccionRepositoryNEW extends JpaRepository<Coleccion,Long> {
    Coleccion findColeccionByHandle(String handle);

    List<Coleccion> findTop10ByOrderByIdentificadorDesc();

    @Query("SELECT c FROM Coleccion c WHERE c.estaOculto = false")
    List<Coleccion> obtenerColeccionesActivas();

    @Query(
            value = "SELECT c FROM Coleccion c WHERE c.estaOculto = false",
            countQuery = "SELECT COUNT(c) FROM Coleccion c WHERE c.estaOculto = false"
    )
    Page<Coleccion> obtenerColeccionesActivasPaginadas(Pageable pageable);

    @Query("SELECT c FROM Coleccion c WHERE c.estaOculto = false and c.handle = :handle")
    Coleccion obtenerColeccionPorHandle(String handle);

    @Query(value = """
    SELECT c.nombre
    FROM hecho h
    JOIN categoria c ON h.categoria_id = c.id
    GROUP BY c.nombre
    ORDER BY COUNT(*) DESC
    LIMIT 1
""", nativeQuery = true)
    String nombreCategoria();

    @Query(value = """
    SELECT COUNT(*)
    FROM hecho
    GROUP BY categoria_id
    ORDER BY COUNT(*) DESC
    LIMIT 1
""", nativeQuery = true)
    Long cantidadCategoria();

    @Query("""
    SELECT h.fechaAcontecimiento
    FROM Hecho h
    WHERE h.categoriaId = :categoriaId
    GROUP BY h.fechaAcontecimiento
    ORDER BY COUNT(h) DESC
    """)
    String diaConMasHechos(Long categoriaId);

    @Query("""
    SELECT COUNT(h)
    FROM Hecho h
    WHERE h.categoriaId = :categoriaId
    GROUP BY h.fechaAcontecimiento
    ORDER BY COUNT(h) DESC
    """)
    Long cantidadHechosEnEseDia(Long categoriaId);

    @Query("SELECT COUNT(h) FROM Coleccion c JOIN c.hechosAsociados h WHERE c.identificador = :id AND h.oculto = false")
    Integer countHechosByColeccionIdAndNoOculto(@Param("id") Long id);

    // Para obtener Hechos Consensuados por Handle (Solo visibles)
    @Query("SELECT h FROM Coleccion c JOIN c.hechosConsensuados h WHERE c.handle = :handle AND h.oculto = false")
    List<Hecho> findHechosConsensuadosNoOcultosPorHandle(@Param("handle") String handle);

    // Para obtener Hechos Asociados por Handle (Solo visibles)
    @Query("SELECT h FROM Coleccion c JOIN c.hechosAsociados h WHERE c.handle = :handle AND h.oculto = false")
    List<Hecho> findHechosAsociadosNoOcultosPorHandle(@Param("handle") String handle);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM coleccion_hecho_asociados WHERE coleccionId = :id", nativeQuery = true)
    void vaciarAsociados(@Param("id") Long idColeccion);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM coleccion_hecho_consensuado WHERE coleccionId = :id", nativeQuery = true)
    void vaciarConsensuados(@Param("id") Long idColeccion);
}
