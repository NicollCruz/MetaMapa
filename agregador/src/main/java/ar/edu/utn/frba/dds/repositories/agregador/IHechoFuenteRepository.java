package ar.edu.utn.frba.dds.repositories.agregador;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Fuente;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IHechoFuenteRepository extends JpaRepository<Hecho, Long> {
    List<Hecho> findTop10ByOrderByIdentificadorDesc();

    @Query("SELECT h FROM Hecho h WHERE h.fuenteOrigen = 'PROXY' and h.oculto = false")
    List<Hecho> obtenerHechosProxy();

    @Query("SELECT h FROM Hecho h WHERE h.fuenteOrigen = 'DINAMICA' and h.oculto = false")
    List<Hecho> obtenerHechosDinamica();

    @Query("SELECT h FROM Hecho h WHERE h.fuenteOrigen = 'ESTATICA' and h.oculto = false")
    List<Hecho> obtenerHechosEstatica();

    @Query("SELECT h FROM Hecho h WHERE h.oculto = false " +
            "AND (:idOrigen IS NULL OR h.idOrigen = :idOrigen) " +
            "AND (:fuenteOrigen IS NULL OR h.fuenteOrigen = :fuenteOrigen)")
    Page<Hecho> findHechosActivos(@Param("idOrigen") Long idOrigen,
                                  @Param("fuenteOrigen") Fuente fuenteOrigen,
                                  Pageable pageable);

    List<Hecho> findByOcultoFalse();

    @Query("SELECT h FROM Hecho h WHERE h.oculto = false and h.identificador = :id")
    Hecho obtenerHechoActivo(Long id);

    @Query("SELECT COUNT(h) FROM Hecho h WHERE h.oculto = false")
    Long countHechosNoOcultos();

    @Query ("SELECT h from Hecho h where h.propietarioId = :idUsuario")
    Page<Hecho> findHechosByIdUsuario(Long idUsuario, Pageable pageable);

    // Busca hechos asociados NO ocultos
    @Query("SELECT h FROM Coleccion c JOIN c.hechosAsociados h WHERE c.handle = :handle AND h.oculto = false")
    Page<Hecho> findAsociadosByColeccionHandle(@Param("handle") String handle, Pageable pageable);

    // Busca hechos consensuados NO ocultos
    @Query("SELECT h FROM Coleccion c JOIN c.hechosConsensuados h WHERE c.handle = :handle AND h.oculto = false")
    Page<Hecho> findConsensuadosByColeccionHandle(@Param("handle") String handle, Pageable pageable);

    List<Hecho> findByFuenteOrigenAndNombreFuenteAndOcultoFalse(Fuente fuenteOrigen, String nombreFuente);

    List<Hecho> findByFuenteOrigenAndNombreFuente(Fuente fuenteOrigen, String nombreFuente);
}
