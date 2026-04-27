package ar.edu.utn.frba.dds.repositories.implementacion;

import ar.edu.utn.frba.dds.entities.dtos.output.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.repositories.IEstadisticasRepository;
import ar.edu.utn.frba.dds.services.IWebClientService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EstadisticasRepository implements IEstadisticasRepository {

    private final IWebClientService webClientService;

    public EstadisticasRepository(IWebClientService webClientService) {
        this.webClientService = webClientService;
    }

    @Override
    public List<ColeccionOutputDTO> obtenerColecciones() {
        //obtengo de la DB
        return List.of();
    }

    @Override
    public List<CategoriaOutputDTO> obtenerCategorias() {
        //obtengo de la DB
        return List.of();
    }
}
