package ar.edu.utn.frba.dds.repositories.comun;

import ar.edu.utn.frba.dds.usuarios_entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ICategoriaRepository extends JpaRepository<Categoria,Long> {

    // Para hallar por nombre, ignorando las mayúsculas
    Categoria findByNombreIgnoreCase(String nombre);
}
