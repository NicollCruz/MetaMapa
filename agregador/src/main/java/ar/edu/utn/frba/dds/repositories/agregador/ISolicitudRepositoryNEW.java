package ar.edu.utn.frba.dds.repositories.agregador;

import ar.edu.utn.frba.dds.agregador_entities.solicitudes.Solicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ISolicitudRepositoryNEW extends JpaRepository<Solicitud,Long>
{
    @Query("SELECT s FROM Solicitud s WHERE s.estado.estado = 'PENDIENTE'")
    List<Solicitud> obtenerSolicitudesPendientes();

    @Query("SELECT s FROM Solicitud s WHERE s.estado.estado = 'PENDIENTE' and s.identificador = :solicitudId")
    Solicitud obtenerSolicitudPendiente(Long solicitudId);

    @Query("SELECT COUNT(s) FROM Solicitud s WHERE s.estado.estado = 'RECHAZADOSPAM'")
    long cantidadDeRechazadosSpam();

    @Query(value = "SELECT " +
            "CAST(COUNT(CASE WHEN estado = 'APROBADO' THEN 1 END) AS SIGNED), " +
            "CAST(COUNT(CASE WHEN estado = 'PENDIENTE' THEN 1 END) AS SIGNED), " +
            "CAST(COUNT(CASE WHEN estado IN ('RECHAZADO', 'RECHAZADOSPAM') THEN 1 END) AS SIGNED) " +
            "FROM Solicitud WHERE usuario_id = :id",
            nativeQuery = true)
    List<Object[]> obtenerSolicitudes(long id);


}
