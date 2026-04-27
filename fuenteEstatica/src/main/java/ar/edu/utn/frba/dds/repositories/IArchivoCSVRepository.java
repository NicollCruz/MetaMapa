package ar.edu.utn.frba.dds.repositories;

import ar.edu.utn.frba.dds.models.entities.ArchivoCSV;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IArchivoCSVRepository extends JpaRepository<ArchivoCSV,Long> {
}
