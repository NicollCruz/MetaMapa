package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.exceptionHandler.ServiceValidationException;
import ar.edu.utn.frba.dds.models.dtos.input.ArchivoCSVInputDTO;
import ar.edu.utn.frba.dds.models.dtos.input.HechoFuenteInputDTO;
import ar.edu.utn.frba.dds.models.dtos.output.ArchivoCSVOutputDTO;
import ar.edu.utn.frba.dds.models.entities.ArchivoCSV;
import ar.edu.utn.frba.dds.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.repositories.IArchivoCSVRepository;
import ar.edu.utn.frba.dds.services.IFuenteEstaticaService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FuenteEstaticaService implements IFuenteEstaticaService
{
    private final IArchivoCSVRepository archivoCSVRepository;

    public FuenteEstaticaService(IArchivoCSVRepository archivoCSVRepository)
    {
        this.archivoCSVRepository = archivoCSVRepository;
    }

    @Override
    public List<HechoFuenteInputDTO> obtenerTodosLosHechos() {
        List<ArchivoCSV> archivosCSVs = archivoCSVRepository.findAll();
        return archivosCSVs.stream()
                .flatMap(a -> {return a.obtenerTodosLosHechos().stream();}) // aplana todas las listas de Hecho
                .map(this::hechoAAgregador) // transforma cada Hecho en HechoFuenteOutputDTO
                .toList();
    }


    @Override
    public List<HechoFuenteInputDTO> obtenerHechosPorCSV(Long identificador) {
        ArchivoCSV csv = obtenerArchivoCSVRepo(identificador);
        return csv.obtenerTodosLosHechos().stream().map(this::hechoAAgregador).toList();
    }


    @Override
    public List<ArchivoCSVOutputDTO> obtenerArchivosCSV() {
        List<ArchivoCSV> archivosCSVs = archivoCSVRepository.findAll();
        if( archivosCSVs.isEmpty()) {
            throw new ServiceValidationException("No se han encontrado archivos csvs.");
        }
        return archivosCSVs.stream().map(this::csvToDTO).toList();
    }


    @Override
    public ArchivoCSVOutputDTO obtenerArchivoCSV(Long identificadorCSV){
        ArchivoCSV csv = obtenerArchivoCSVRepo(identificadorCSV);
        return this.csvToDTO(csv);
    }


    @Override
    public ArchivoCSVOutputDTO agregarArchivoCSV(ArchivoCSVInputDTO nuevoCSV) {
            ArchivoCSV csv = new ArchivoCSV(nuevoCSV.getNombreCSV(), nuevoCSV.getRutaCSV());
            archivoCSVRepository.save(csv);
            return this.csvToDTO(csv);
    }


    @Override
    public void eliminarArchivoCSV(Long identificadorArchivoCSV){
        obtenerArchivoCSVRepo(identificadorArchivoCSV);
        archivoCSVRepository.deleteById(identificadorArchivoCSV);
    }

    private ArchivoCSV obtenerArchivoCSVRepo(Long identificadorArchivoCSV) {
        ArchivoCSV toRet = archivoCSVRepository.findById(identificadorArchivoCSV).orElse(null);
        if (toRet == null) {
            throw new ServiceValidationException("Archivo csv no encontrado.");
        }
        return toRet;
    }

    private ArchivoCSVOutputDTO csvToDTO(ArchivoCSV archivoCSV) {
        return new ArchivoCSVOutputDTO(archivoCSV.getIdentificador(), archivoCSV.getNombreCSV(), archivoCSV.getRutaCSV());
    }

    private HechoFuenteInputDTO hechoAAgregador(Hecho hecho) {
        String nombreCategoria = hecho.getCategoria().getNombre();
        return new HechoFuenteInputDTO(hecho.getIdentificador(), hecho.getTitulo(), hecho.getDescripcion(), nombreCategoria,
                hecho.getLatitud(), hecho.getLongitud(), hecho.getNombre(), hecho.getFechaAcontecimiento());
    }

}

