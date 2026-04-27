package ar.edu.utn.frba.dds.repositories.comun;

import ar.edu.utn.frba.dds.usuarios_entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ICategoriaRepositoryNEW extends JpaRepository<Categoria,Long> {

    Optional<Categoria> findByNombreIgnoreCase(String nombre);

    /*void agregarCategoria(Categoria categoria);

    void eliminarCategoria (String nombre);

    List<Categoria> obtenerCategorias();

    Categoria obtenerCategoria(Long identificador);

    Categoria buscarCategoriaPorNombre(String nombre);
*/
}
