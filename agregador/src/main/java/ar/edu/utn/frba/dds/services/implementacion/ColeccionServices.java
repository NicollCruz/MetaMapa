package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.ExceptionHandlers.ServiceValidationException;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.IAlgoritmoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.convertidores.ColeccionAlgoritmoConsensoConverter;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Fuente;
import ar.edu.utn.frba.dds.agregador_entities.hechos.FuenteData;
import ar.edu.utn.frba.dds.dtos.input.agregador.*;
import ar.edu.utn.frba.dds.dtos.output.agregador.*;
import ar.edu.utn.frba.dds.agregador_entities.ValidadorPermisos;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.Coleccion;
import ar.edu.utn.frba.dds.agregador_entities.criterios.*;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import ar.edu.utn.frba.dds.repositories.agregador.IFuenteRepository;
import ar.edu.utn.frba.dds.repositories.agregador.IHechoFuenteRepository;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.ModoNavegacion;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;
import ar.edu.utn.frba.dds.repositories.agregador.IColeccionRepositoryNEW;
import ar.edu.utn.frba.dds.services.IColeccionServices;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ColeccionServices implements IColeccionServices
{
    private final IColeccionRepositoryNEW coleccionesRepository;
    private final IHechoFuenteRepository hechoFuenteRepository;
    private final IFuenteRepository fuenteRepository;

    private final MetodosEnComunServices metodosEnComunServices;
    ColeccionAlgoritmoConsensoConverter coleccionAlgoritmoConsensoConverter;
    ValidadorPermisos validarAdministrador;

    public ColeccionServices(IColeccionRepositoryNEW coleccionesRepository,
                             IHechoFuenteRepository hechoFuenteRepository,
                             IFuenteRepository fuenteRepository,
                             MetodosEnComunServices metodosEnComunServices) {
        this.coleccionesRepository = coleccionesRepository;
        this.hechoFuenteRepository = hechoFuenteRepository;
        this.fuenteRepository = fuenteRepository;

        this.coleccionAlgoritmoConsensoConverter = new ColeccionAlgoritmoConsensoConverter();
        this.validarAdministrador = new ValidadorPermisos();
        this.metodosEnComunServices = metodosEnComunServices;
    }

    @Override
    public PageResponseAgregadorDTO<ColeccionOutputDTO> obtenerColeccionesDatos(Pageable pageable)
    {
        Page<Coleccion> coleccionesPaginadas = coleccionesRepository.obtenerColeccionesActivasPaginadas(pageable);

        List<ColeccionOutputDTO> contenidoDTO = coleccionesPaginadas.getContent().stream().map( c -> metodosEnComunServices.coleccionToDTO(c, false)).collect(Collectors.toList());

        return new PageResponseAgregadorDTO<>(
                coleccionesPaginadas.getNumber(),
                coleccionesPaginadas.getSize(),
                coleccionesPaginadas.getTotalElements(),
                coleccionesPaginadas.getTotalPages(),
                contenidoDTO
        );
    }

    @Override //FIXME: MODIFICAR
    public ColeccionOutputDTO crearColeccion(CreacionDeColeccionDTO creacionDeColeccionDTO, Long idUsuario)
    {
        Usuario administradorActual = metodosEnComunServices.obtenerAdministrador(idUsuario);

        System.out.println("************************************************");
        System.out.println("Service creando colección");
        System.out.println("Titulo: " + creacionDeColeccionDTO.getTitulo());
        System.out.println("Criterios: " + creacionDeColeccionDTO.getCriterios());
        System.out.println("Fuente: " + creacionDeColeccionDTO.getFuenteNueva());
        System.out.println("Algoritmo: " + creacionDeColeccionDTO.getAlgoritmoDeConsenso());
        System.out.println("************************************************");

        Coleccion nuevaColeccion = construirColeccion(creacionDeColeccionDTO, administradorActual);

        try {
            coleccionesRepository.save(nuevaColeccion);
        } catch (Exception e) {
            throw new ServiceValidationException("Error al guardar la colección: " + e.getMessage());
        }

        return metodosEnComunServices.coleccionToDTO(nuevaColeccion);
    }

    @Override
    public PageResponseAgregadorDTO<ColeccionDataInputDTO> listarColecciones(Pageable page) {
        Page<Coleccion> coleccion = coleccionesRepository.obtenerColeccionesActivasPaginadas(page);

        List<ColeccionDataInputDTO> contenidoDto = coleccion.getContent().stream()
                .map(metodosEnComunServices::coleccionAgregadorToDTO) // Asumo que tienes este método privado o un Mapper
                .collect(Collectors.toList());

        // 3. Retornar la respuesta con la estructura de paginación
        return new PageResponseAgregadorDTO<>(
                coleccion.getNumber(),       // page
                coleccion.getSize(),         // size
                coleccion.getTotalElements(),// totalElementos (long)
                coleccion.getTotalPages(),   // totalPaginas
                contenidoDto              // la lista convertida
        );
    }

    @Override
    public ColeccionDataInputDTO obtenerColeccion(String handle) {
        Coleccion coleccion = metodosEnComunServices.obtenerYValidarColeccion(handle);
        return metodosEnComunServices.coleccionAgregadorToDTO(coleccion);
    }

    // Método para ASOCIADOS
    public PageResponseAgregadorDTO<HechoOutputDTO> obtenerHechosAsociados(String handle, Pageable pageable) {

        Coleccion coleccion = metodosEnComunServices.obtenerYValidarColeccion(handle);

        Page<Hecho> page = hechoFuenteRepository.findAsociadosByColeccionHandle(coleccion.getHandle(), pageable);

        // 3. Mapear
        List<HechoOutputDTO> dtos = page.getContent().stream()
                .map(metodosEnComunServices::hechoADTO) // Asumo que tienes este método privado o un Mapper
                .collect(Collectors.toList());

        // 4. Retornar
        return new PageResponseAgregadorDTO<>(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                dtos
        );
    }

    // Método para CONSENSUADOS
    public PageResponseAgregadorDTO<HechoOutputDTO> obtenerHechosConsensuados(String handle, Pageable pageable) {

        metodosEnComunServices.obtenerYValidarColeccion(handle);

        Page<Hecho> page = hechoFuenteRepository.findConsensuadosByColeccionHandle(handle, pageable);

        List<HechoOutputDTO> dtos = page.getContent().stream()
                .map(metodosEnComunServices::hechoADTO)
                .collect(Collectors.toList());

        return new PageResponseAgregadorDTO<>(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                dtos
        );
    }

    @Override
    public void eliminarColeccion(String handle, Long idAdmin)
    {
        metodosEnComunServices.obtenerAdministrador(idAdmin);

        Coleccion coleccion = metodosEnComunServices.obtenerYValidarColeccion(handle);

        coleccion.ocultar();

        try {
            coleccionesRepository.save(coleccion);
        } catch(Exception e)
        {
            throw new ServiceValidationException("No se ha podido eliminar la colección.");
        }
    }

    @Override
    public ColeccionOutputDTO actualizarColeccion(ActualizarColeccionInputDTO dto, String handle) {
        System.out.printf("==================== DEBUG UPDATE COLECCION ====================%n");
        System.out.printf(">> Handle recibido: '%s'%n", handle);
        System.out.printf(">> ID Admin: %s%n", dto.getIdAdmin());
        System.out.printf(">> Título: '%s'%n", dto.getTitulo());
        System.out.printf(">> Descripción: '%s'%n", dto.getDescripcion());
        System.out.printf(">> Algoritmo Consenso: '%s'%n", dto.getAlgoritmoDeConsenso());
        System.out.printf(">> Fuente Nueva (String): '%s'%n", dto.getFuenteNueva());

        // Verificamos la lista de Fuentes
        if (dto.getFuentes() != null) {
            System.out.printf(">> Lista Fuentes: %d elementos -> %s%n", dto.getFuentes().size(), dto.getFuentes());
        } else {
            System.out.printf(">> Lista Fuentes: NULL%n");
        }

        // Verificamos la lista de Criterios (¡Esto es lo que más te interesa por lo que vimos recién!)
        if (dto.getCriterios() != null) {
            System.out.printf(">> Lista Criterios: %d elementos%n", dto.getCriterios().size());
            dto.getCriterios().forEach(c ->
                    System.out.printf("   - Tipo: %s | Valor: %s | Secundario: %s%n", c.getTipo(), c.getValor(), c.getValorSecundario())
            );
        } else {
            System.out.printf(">> Lista Criterios: NULL%n");
        }
        System.out.printf("================================================================%n");
        // --- FIN DEBUG LOGS ---

        metodosEnComunServices.obtenerAdministrador(dto.getIdAdmin());

        Coleccion coleccion = metodosEnComunServices.obtenerYValidarColeccion(handle);

        coleccion.actualizarColeccion(dto.getTitulo(), dto.getDescripcion());

        if (dto.getFuenteNueva() != null) {
            Fuente nuevaFuente = obtenerFuente(dto.getFuenteNueva());
            coleccion.setearFuente(nuevaFuente);
        }

        if( dto.getFuentes() != null) {
            List<FuenteData> fuenteData = new ArrayList<>();
            for (FuenteInputDTO fuenteInputDTO : dto.getFuentes()) {
                FuenteData fuenteNuevaAAgregar = fuenteRepository.findById(fuenteInputDTO.getId()).orElse(null);
                if (Objects.isNull(fuenteNuevaAAgregar)) {
                    throw new ServiceValidationException("Fuente no encontrado");
                }
                fuenteData.add(fuenteNuevaAAgregar);
            }
            coleccion.agregarFuentes(fuenteData);
        }

        coleccion.limpiarCriterios();

        try {
            List<Criterio> nuevos = dto.getCriterios().stream()
                    .map(ConversorDeCriterio::construir)
                    .toList();
            coleccion.agregarVariosCriterios(nuevos);
        } catch(Exception ignored) {
        }

        vaciarColeccion(coleccion.getIdentificador());

        IAlgoritmoDeConsenso algoritmoDeConsenso = coleccionAlgoritmoConsensoConverter.convertToEntityAttribute(dto.getAlgoritmoDeConsenso());

        coleccion.setAlgoritmoDeConsenso(algoritmoDeConsenso);

        try {
            coleccionesRepository.save(coleccion);
        } catch (Exception e) {
            throw new ServiceValidationException("No se ha podido actualizar la colección.");
        }

        return metodosEnComunServices.coleccionToDTO(coleccion);
    }


    @Override
    public void agregarCriterioAcoleccion(CriterioInputDTO criterio, String handle) {
        Coleccion coleccion = metodosEnComunServices.obtenerYValidarColeccion(handle);

        Criterio criterioNuevo = ConversorDeCriterio.construir(criterio);

        coleccion.agregarCriterio(criterioNuevo);

        vaciarColeccion(coleccion.getIdentificador());

        recargarHechos(coleccion);

        try {
            coleccionesRepository.save(coleccion);
        } catch (Exception e) {
            throw new ServiceValidationException("No se ha podido agregar el criterio a la colección.");
        }
    }


    @Override
    public List<CriterioOutputDTO> listarCriteriosPorColeccion(String handle){
        Coleccion coleccion = metodosEnComunServices.obtenerYValidarColeccion(handle);

        List<Criterio> criterios = coleccion.getCriterios();

        return criterios.stream().map(metodosEnComunServices::criterioADTO).collect(Collectors.toList());
    }


    @Override
    public void eliminarCriterioDeColeccion(String coleccion_handle, CriterioEliminacionDTO criterioEliminacionDTO){
        metodosEnComunServices.obtenerAdministrador(criterioEliminacionDTO.getIdUsuario());

        Coleccion coleccionAEliminar = metodosEnComunServices.obtenerYValidarColeccion(coleccion_handle);

        coleccionAEliminar.eliminarCriterio(criterioEliminacionDTO.getIdCriterio());

        vaciarColeccion(coleccionAEliminar.getIdentificador());
        recargarHechos(coleccionAEliminar);

        try{
            coleccionesRepository.save(coleccionAEliminar);
        } catch(Exception e)
        {
            throw new ServiceValidationException("No se ha podido eliminar el criterio de la colección.");
        }
    }

    @Override
    public void asignarAlgoritmoConsenso(String coleccion_Handle, AsignarAlgoritmoConsensoDTO datos) //actualizar
    {
        metodosEnComunServices.obtenerAdministrador(datos.getIdUsuario());

        Coleccion coleccionConNuevoAlgoritmo = metodosEnComunServices.obtenerYValidarColeccion(coleccion_Handle);

        IAlgoritmoDeConsenso nuevoAlgoritmoConsenso = coleccionAlgoritmoConsensoConverter.convertToEntityAttribute(datos.getTipo());

        coleccionConNuevoAlgoritmo.agregarAlgoritmoConsenso(nuevoAlgoritmoConsenso);

        vaciarColeccion(coleccionConNuevoAlgoritmo.getIdentificador());
        recargarHechos(coleccionConNuevoAlgoritmo);

        try{
            coleccionesRepository.save(coleccionConNuevoAlgoritmo);
        } catch(Exception e){
            throw new ServiceValidationException("No se ha podido reasignar el algoritmo de consenso.");
        }
    }

    // Para retornar TODOS los hechos de una colección
    @Override
    public List<HechoOutputDTO> obtenerTodosLosHechosPorColeccion(String handle) {
        Coleccion coleccion = popularColeccion(handle);
        return coleccion.obtenerHechosAsociados().stream().map(metodosEnComunServices::hechoADTO).collect(Collectors.toList());
    }

    @Override
    public List<HechoOutputDTO> filtrarHechosDeColeccion(String handle, List<CriterioInputDTO> criterio){

        //Obtenemos la coleccion
        Coleccion coleccion = popularColeccion(handle);

        // Transformamos el criterio a domain
        List<Criterio> nuevoCriterios = new ArrayList<>();


        for( CriterioInputDTO criterioDTO : criterio){
            Criterio criterioToAdd = ConversorDeCriterio.construir(criterioDTO);
            System.out.println(criterioToAdd);
            nuevoCriterios.add(criterioToAdd);
        }

        // retornamos la lista con el nuevo criterio
        List<Hecho> coleccionDeHechos = coleccion.obtenerHechosPorCriterio(nuevoCriterios);

        System.out.println(coleccionDeHechos);

        return coleccionDeHechos.stream().map(metodosEnComunServices::hechoADTO).collect(Collectors.toList());
    }

    // NOTE: HECHO PRINCIPAL PARA RECARGAR LOS HECHOS ASOCIADOS A UNA COLECCIÓN.
    @Transactional("agregadorTransactionManager")
    @Scheduled(cron = "30 */1 * * * *")
    public void actualizarColeccionesCadaUnaHora() {
        List<Coleccion> colecciones = coleccionesRepository.obtenerColeccionesActivas();
        for (Coleccion coleccion : colecciones) {
            recargarHechos(coleccion);
        }
    }

    private void recargarHechos(Coleccion coleccion)
    {
        // FIXME: REFACTORIZAR
        /*
        Fuente fuente = coleccion.getFuenteOrigen();

        List<Hecho> hechos;


        switch (fuente) {
            case PROXY -> {
                hechos = hechoFuenteRepository.obtenerHechosProxy();
            }
            case ESTATICA -> {
                hechos = hechoFuenteRepository.obtenerHechosEstatica();
            }
            case DINAMICA -> {
                hechos = hechoFuenteRepository.obtenerHechosDinamica();
            }
            default -> {
                throw new ServiceValidationException("No se pudo insertar los hechos de fuente a la colección.");
            }
        }

         */

        List<Hecho> hechos = obtenerHechosDeFuentes(coleccion.getFuentesAsociadas());

        for (Hecho hecho : hechos) {
            coleccion.cargarHecho(hecho);
        }

        try {
            coleccionesRepository.save(coleccion);
        } catch(Exception e) {
            throw new ServiceValidationException("No se ha podido cargar los hechos");
        }
    }

    // ------ [MÉTODOS DE USO INTERNO] ------
    private List<Hecho> obtenerHechosDeFuentes(List<FuenteData> fuentes) {
        List<Hecho> toRet = new ArrayList<>();
        for( FuenteData fuente : fuentes ) {
            List<Hecho> hechos = hechoFuenteRepository.findByFuenteOrigenAndNombreFuenteAndOcultoFalse(fuente.getFuenteOrigen(), fuente.getNombreFuente());
            toRet.addAll(hechos);
        }
        return toRet;
    }


    private Fuente obtenerFuente(String fuente) {
        return switch (fuente.toUpperCase()) {
            case "PROXY" -> Fuente.PROXY;
            case "DINAMICA" -> Fuente.DINAMICA;
            case "ESTATICA" -> Fuente.ESTATICA;
            default -> throw new ServiceValidationException("Tipo de fuente desconocido: " + fuente);
        };
    }

    // Auxiliar para crear la colección
    private Coleccion construirColeccion(CreacionDeColeccionDTO creacionDeColeccionDTO, Usuario administrador)
    {
        IAlgoritmoDeConsenso algoritmoDeConsenso = coleccionAlgoritmoConsensoConverter.
                convertToEntityAttribute(creacionDeColeccionDTO.getAlgoritmoDeConsenso());

        //Fuente fuenteNueva = obtenerFuente(creacionDeColeccionDTO.getFuenteNueva());

        Coleccion toRet = new Coleccion(creacionDeColeccionDTO.getTitulo(),
                creacionDeColeccionDTO.getDescripcion(),
                administrador.getIdentificador(),
                algoritmoDeConsenso);


        //toRet.setearFuente(fuenteNueva);

        if( creacionDeColeccionDTO.getCriterios() != null && !creacionDeColeccionDTO.getCriterios().isEmpty()) {

            List<Criterio> nuevosCriterios = transformarCriterioDTO(creacionDeColeccionDTO.getCriterios());

            toRet.agregarVariosCriterios(nuevosCriterios);
        }

        for( FuenteInputDTO fuente : creacionDeColeccionDTO.getFuentes() )
        {
            FuenteData nuevaFuente = fuenteRepository.findById(fuente.getId()).orElse(null);
            if( Objects.isNull(nuevaFuente) ) {
                throw new ServiceValidationException("La siguiente fuente: " + fuente.getId() + " no existe");
            }
            toRet.agregarFuenteAsociada(nuevaFuente);
        }

        return toRet;
    }

    private List<Criterio> transformarCriterioDTO(List<CriterioInputDTO> criteriosATransformar)
    {
        return criteriosATransformar.stream().map(ConversorDeCriterio::construir).collect(Collectors.toList());
    }

    private Coleccion popularColeccion(String handle) {
        try {

            Coleccion c = metodosEnComunServices.obtenerYValidarColeccion(handle);

            List<Hecho> asociados = coleccionesRepository.findHechosAsociadosNoOcultosPorHandle(handle);
            List<Hecho> consensuados = coleccionesRepository.findHechosConsensuadosNoOcultosPorHandle(handle);

            c.setearListaAsociados(asociados);
            c.setearListaConsensuados(consensuados);

            return c;
        } catch(Exception e) {
            throw new ServiceValidationException("Ha ocurrido un error a la hora de popular la coleccion");
        }
    }

    private void vaciarColeccion(Long idColeccion) {
        try {
            coleccionesRepository.vaciarAsociados(idColeccion);
            coleccionesRepository.vaciarConsensuados(idColeccion);
        } catch (Exception e) {
            throw new ServiceValidationException("Ha ocurrideo un error en la base de datos");
        }
    }
}