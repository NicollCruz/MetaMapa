package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.agregador_entities.colecciones.Coleccion;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.IAlgoritmoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.ResultadoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.TipoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import ar.edu.utn.frba.dds.repositories.agregador.IColeccionRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.agregador.IHechoFuenteRepository;
import ar.edu.utn.frba.dds.repositories.agregador.IResultadoDeConsensoRepository;

import ar.edu.utn.frba.dds.services.IConsensoService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ConsensoService implements IConsensoService {

    @Autowired
    private IHechoFuenteRepository hechoRepository;

    @Autowired
    private IResultadoDeConsensoRepository resultadoRepository;

    @Autowired
    private ConsensoRegistry consensoRegistry;

    @Autowired
    private final IColeccionRepositoryNEW coleccionesRepository;



    public ConsensoService (
            IResultadoDeConsensoRepository resultadoRepository,
            IHechoFuenteRepository hechoRepository,
            ConsensoRegistry consensoRegistry,
            IColeccionRepositoryNEW coleccionesRepository
    ){
        this.resultadoRepository = resultadoRepository;
        this.hechoRepository = hechoRepository;
        this.consensoRegistry = consensoRegistry;
        this.coleccionesRepository = coleccionesRepository;
    }



    public void ejecutarTodosLosConsensos() {
        List<Hecho> todosLosHechos = hechoRepository.findByOcultoFalse();

        for (IAlgoritmoDeConsenso estrategia : consensoRegistry.obtenerTodos().values()) {
            TipoDeConsenso tipo = estrategia.tipoDeConsenso();

            resultadoRepository.deleteByTipoDeConsenso(tipo);

            List<Hecho> consensuados = estrategia.consensuar(todosLosHechos);
            List<ResultadoDeConsenso> resultados = consensuados.stream()
                    .map(h -> {
                        ResultadoDeConsenso r = new ResultadoDeConsenso();
                        r.setHecho(h);
                        r.setTipoDeConsenso(estrategia.tipoDeConsenso());
                        r.setFechaEvaluacion(LocalDateTime.now());
                        return r;
                    })
                    .toList();
            resultadoRepository.saveAll(resultados);
        }
    }

    // NOTE: PARA RECARGAR LOS HECHOS CONSENSUADOS
    @Transactional("agregadorTransactionManager")
    @Scheduled(cron = "0 55 17 * * *")
    public void ejecutarTareaDeConsenso() {
        ejecutarTodosLosConsensos();

        List<Coleccion> colecciones = coleccionesRepository.obtenerColeccionesActivas();

        for (Coleccion coleccion : colecciones){
            IAlgoritmoDeConsenso algoritmoDeConsenso = coleccion.getAlgoritmoDeConsenso();
            List<Hecho> hechos = coleccion.getHechosAsociados();
            List<Hecho> hechosConsensuados = resultadoRepository.findHechosConsensuados(hechos, algoritmoDeConsenso.tipoDeConsenso());
            coleccion.setearListaConsensuados(hechosConsensuados);
        }
        coleccionesRepository.saveAll(colecciones);
    }

}

