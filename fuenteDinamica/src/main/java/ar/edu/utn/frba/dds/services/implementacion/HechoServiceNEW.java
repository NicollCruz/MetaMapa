package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.dinamica_entities.Coordenada;
import ar.edu.utn.frba.dds.dinamica_entities.dtos.input.*;
import ar.edu.utn.frba.dds.dinamica_entities.dtos.output.*;
import ar.edu.utn.frba.dds.dinamica_entities.hechos.*;
import ar.edu.utn.frba.dds.exceptionHandler.ServiceValidationException;
import ar.edu.utn.frba.dds.repositories.comun.*;
import ar.edu.utn.frba.dds.repositories.dinamica.IFuenteDinamicaRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.dinamica.IModificacionHechoRepositoryNEW;
import ar.edu.utn.frba.dds.services.IHechoServiceNEW;
import ar.edu.utn.frba.dds.usuarios_entities.Categoria;
import ar.edu.utn.frba.dds.usuarios_entities.Ubicaciones.Ciudad;
import ar.edu.utn.frba.dds.usuarios_entities.Ubicaciones.Provincia;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class HechoServiceNEW implements IHechoServiceNEW {

    private final IFuenteDinamicaRepositoryNEW fuenteDinamicaRepositoryNEW;
    private final IModificacionHechoRepositoryNEW  modificacionHechoRepositoryNEW;
    private final ICiudadRepositoryNEW ciudadRepositoryNEW;
    private final IUsuarioRepositoryDinamicaNEW usuarioRepositoryNEW;
    private final ICategoriaRepository categoriaRepository;

    public HechoServiceNEW(IFuenteDinamicaRepositoryNEW fuenteDinamicaRepositoryNEW,
                           ICiudadRepositoryNEW ciudadRepositoryNEW,
                           IUsuarioRepositoryDinamicaNEW usuarioRepositoryNEW,
                           ICategoriaRepository categoriaRepository,
                           IModificacionHechoRepositoryNEW  modificacionHechoRepositoryNEW) {
        this.fuenteDinamicaRepositoryNEW = fuenteDinamicaRepositoryNEW;
        this.ciudadRepositoryNEW = ciudadRepositoryNEW;
        this.usuarioRepositoryNEW = usuarioRepositoryNEW;
        this.categoriaRepository = categoriaRepository;
        this.modificacionHechoRepositoryNEW = modificacionHechoRepositoryNEW;
    }

    @Override
    public HechoOutputDTO crearHecho(HechoInputDTO hechoInputDTO) {
        this.validarHecho(hechoInputDTO, hechoInputDTO.getUsuarioId());

        Coordenada coordenada = gestionarCoordenada(hechoInputDTO.getLatitud(), hechoInputDTO.getLongitud(), hechoInputDTO.getCiudadId());

        Hecho nuevoHecho = new Hecho(hechoInputDTO.getTitulo(), hechoInputDTO.getDescripcion(),
                hechoInputDTO.getCategoriaId(), coordenada.getLatitud(),
                coordenada.getLongitud(), hechoInputDTO.getCiudadId(),
                hechoInputDTO.getFechaAcontecimiento(), hechoInputDTO.getUsuarioId());

        // Caso en el que se quiera introducir multimedia -> NOTE: Se puede introducir números y funcionará, hay que validar el path

        if( !(Objects.isNull(hechoInputDTO.getPathMultimedia())) || !(Objects.isNull(hechoInputDTO.getTipoMultimedia())) )
        {
            validarEntradasMultimedia(hechoInputDTO.getPathMultimedia(), hechoInputDTO.getTipoMultimedia());
            //TODO: incluir validación para el path del contenido multimedia -> Preguntar a los profes cómo se haría
            ContenidoMultimedia contenidoMultimedia = new ContenidoMultimedia(hechoInputDTO.getTipoMultimedia(), hechoInputDTO.getPathMultimedia());
            nuevoHecho.agregarMultimedia(contenidoMultimedia);
        }

        fuenteDinamicaRepositoryNEW.save(nuevoHecho);

        return hechoToDTO(nuevoHecho);
    }

    @Override
    public List<HechoFuenteInputDTO> obtenerHechosAgregador()
    {
        List<Hecho> hechos = fuenteDinamicaRepositoryNEW.findByAceptadaTrue();
        if( Objects.isNull(hechos) )
        {
            throw new ServiceValidationException("No hay hechos en la fuente dinámica.");
        }
        return hechos.stream().map(this::hechoAAgregador).collect(Collectors.toList());
    }

    @Override
    public List<HechoFuenteInputDTO> obtenerHechosPorUsuario (Long idUsuario){
        List<Hecho> hechos = fuenteDinamicaRepositoryNEW.findByPropietarioId(idUsuario);
        if( Objects.isNull(hechos) )
        {
            throw new ServiceValidationException("No hay hechos en la fuente dinámica.");
        }
        return hechos.stream().map(this::hechoAAgregador).collect(Collectors.toList());
    }

    @Override
    public List<HechoOutputDTO> obtenerTodosLosHechos()
    {
        return fuenteDinamicaRepositoryNEW.findByAceptadaTrue().stream()
                .map(this::hechoToDTO).collect(Collectors.toList());
    }

    @Override
    public void reasignarCoordenadasHechos() {
        List<Hecho> hechos = fuenteDinamicaRepositoryNEW.findAll();
        for( Hecho hecho : hechos ) {
            Ciudad ciudad = ciudadRepositoryNEW.findById(hecho.getCiudadId()).orElse(null);
            if( ciudad == null ) {
                ciudad = ciudadRepositoryNEW.findRandom().orElse(null);
                if( ciudad == null )
                {
                    throw new ServiceValidationException("Algo salió realmente mal.");
                }
                hecho.setCiudadId(ciudad.getId());
            }
            hecho.setLatitud(ciudad.getLatitud());
            hecho.setLongitud(ciudad.getLongitud());
            fuenteDinamicaRepositoryNEW.save(hecho);
        }
    }

    @Override
    public HechoOutputDTO obtenerHecho(Long hechoId) {
        Hecho hecho = obtenerHechoRepo(hechoId);
        if (hecho.getOculto() || !hecho.getAceptada()) {
            throw new ServiceValidationException("El hecho que está buscando no está disponible.");
        } else {
            return hechoToDTO(obtenerHechoRepo(hechoId));
        }
    }


    @Override
    public List<HechoOutputDTO> obtenerHechosNuevos()
    {
        List<Hecho> hechosNuevos = fuenteDinamicaRepositoryNEW.findByAceptadaFalse();

        return hechosNuevos.stream().filter(h -> !h.fueRechazada()). // devolvemos los que no fueron rechazados antes
                map(this::hechoToDTO).collect(Collectors.toList());
    }

    @Override
    public int obtenerCantidadDeHechosPendientes()
    {
        return fuenteDinamicaRepositoryNEW.findByAceptadaFalse().stream().filter(h -> h.estadoActual() == Estado.PENDIENTE).toList().size();
    }


    // Es necesario que Hecho tenga en EAGER sus modificaciones para así recuperarlas
    @Override
    public Boolean aceptacionHecho(Long hechoId, AceptacionHechoInputDTO aceptacionHechoInputDTO)
    {
        Usuario administrador = obtenerUsuarioRepo(aceptacionHechoInputDTO.getAdministradorId());

        Hecho hecho = obtenerHechoRepo(hechoId);

        if( aceptacionHechoInputDTO.getAceptado() )
        {
            hecho.aceptarHecho(administrador.getIdentificador());
        }
        else
        {
            hecho.rechazarHecho(administrador.getIdentificador());
        }

        fuenteDinamicaRepositoryNEW.save(hecho);

        return true;
    }


    @Override
    public ModificacionOutputDTO modificarHecho(Long hechoId, ModificacionInputDTO modificacionInputDTO)
    {
        Hecho hecho = obtenerHechoRepo(hechoId);

        obtenerUsuarioRepo(modificacionInputDTO.getUsuarioId());

        hecho.validarPropietario(modificacionInputDTO.getUsuarioId());

        hecho.validarPlazoModificacion();

        Coordenada coordenada = gestionarCoordenada(modificacionInputDTO.getNuevaLatitud(), modificacionInputDTO.getNuevaLongitud(), modificacionInputDTO.getNuevaCiudadId());

        ModificacionHecho modificacionHecho = new ModificacionHecho(hecho, modificacionInputDTO.getNuevoTitulo(),
                modificacionInputDTO.getNuevaDescripcion(), modificacionInputDTO.getNuevaCategoriaId(), coordenada.getLatitud(),
                coordenada.getLongitud(), modificacionInputDTO.getNuevaCiudadId(), modificacionInputDTO.getNuevaFechaAcontecimiento());

        // Caso en que se quiera modificar multimedia //NOTE: Se puede introducir números y funcionará, hay que validar el path
        if( modificacionInputDTO.getNuevoPathMultimedia() != null || modificacionInputDTO.getNuevoTipoMultimedia() != null )
        {
            validarEntradasMultimedia(modificacionInputDTO.getNuevoPathMultimedia(), modificacionInputDTO.getNuevoTipoMultimedia());
            ContenidoMultimedia contenidoMultimedia = new ContenidoMultimedia( modificacionInputDTO.getNuevoTipoMultimedia(), modificacionInputDTO.getNuevoPathMultimedia());
            modificacionHecho.agregarMultimedia(contenidoMultimedia);
        }

        hecho.agregarModificacion(modificacionHecho);

        fuenteDinamicaRepositoryNEW.save(hecho);

        return modificacionToDTO(modificacionHecho, hecho, modificacionInputDTO.getUsuarioId());
    }

    @Override
    public List<ModificacionOutputDTO> obtenerModificaciones(Long usuarioId)
    {
        obtenerUsuarioRepo(usuarioId); // Valido permisos

        List<ModificacionHecho> modificaciones = modificacionHechoRepositoryNEW.findByPendiente();

        List<ModificacionOutputDTO> modificacionesDTO = new ArrayList<>();
        for(ModificacionHecho modificacionHecho : modificaciones) // Obtengo una lista de modificaciones de salida con información necesaria a comprender
        {
            Hecho hecho = modificacionHecho.getHecho();
            Long identificador = hecho.getPropietarioId();

            if(Objects.equals(identificador, usuarioId)) {
                ModificacionOutputDTO modificacionOutputDTO = modificacionToDTO(modificacionHecho, hecho, identificador);
                modificacionesDTO.add(modificacionOutputDTO);
            }
        }

        return modificacionesDTO;
    }


    @Override
    public HechoOutputDTO devolucionModificacion(Long hechoId, DevolucionModificacionInputDTO devolucionModificacionInputDTO)
    {
        obtenerUsuarioRepo(devolucionModificacionInputDTO.getAdministradorId());

        ModificacionHecho modificacion = modificacionHechoRepositoryNEW.findById(devolucionModificacionInputDTO.getModificacionId()).orElse(null);
        if ( Objects.isNull(modificacion) )
        {
            throw new ServiceValidationException("La modificacion no existe");
        }

        Hecho hecho = modificacion.getHecho();

        switch(devolucionModificacionInputDTO.getTipo())
        {
            case "APROBADO" -> modificacion.aceptar(devolucionModificacionInputDTO.getAdministradorId());
            case "RECHAZADO" -> modificacion.rechazar(devolucionModificacionInputDTO.getAdministradorId());
            case "SUGERENCIA" -> {
                if( devolucionModificacionInputDTO.getSugerencia() == null)
                {
                    throw new ServiceValidationException("¡Debe enviar un mensaje de sugerencia!");
                }
                modificacion.aceptarConSugerencia(devolucionModificacionInputDTO.getSugerencia(),
                        devolucionModificacionInputDTO.getAdministradorId());
            }
            default -> throw new ServiceValidationException("Se ha enviado una acción inválida");
        }

        fuenteDinamicaRepositoryNEW.save(hecho);

        return hechoToDTO(hecho);
    }

    // *--------------------------------------------------------*
    // Métodos privados
    private void validarHecho(HechoInputDTO hechoInputDTO, Long propietarioId) {
        // validar que la categoria exista
        this.obtenerCategoriaRepo(hechoInputDTO.getCategoriaId());

        // validar que la ciudad existe
        this.obtenerCiudadRepo(hechoInputDTO.getCiudadId());
    }

    private Usuario obtenerUsuarioRepo(Long usuarioId)
    {
        Usuario usuarioPropietario = usuarioRepositoryNEW.findById(usuarioId).orElse(null);
        if( Objects.isNull(usuarioPropietario)){
            throw new ServiceValidationException("El usuario no existe.");
        }
        return usuarioPropietario;
    }

    private Categoria obtenerCategoriaRepo(Long categoriaId)
    {
        Categoria categoria = categoriaRepository.findById(categoriaId).orElse(null);
        if( Objects.isNull(categoria)){
            throw new ServiceValidationException("La categoria no existe.");
        }
        return categoria;
    }

    private Ciudad obtenerCiudadRepo(Long ciudadId)
    {
        Ciudad ciudad = ciudadRepositoryNEW.findById(ciudadId).orElse(null);
        if( Objects.isNull(ciudad)){
            throw new ServiceValidationException("La ciudad no existe.");
        }
        return ciudad;
    }

    private Hecho obtenerHechoRepo(Long hechoId)
    {
        Hecho hecho = fuenteDinamicaRepositoryNEW.findById(hechoId).orElse(null);
        if( Objects.isNull(hecho)){
            throw new ServiceValidationException("El hecho no existe.");
        }
        return hecho;
    }

    private HechoOutputDTO hechoToDTO(Hecho hecho) {
        Categoria categoria =  obtenerCategoriaRepo(hecho.getCategoriaId());
        LocalDate fechaSubida = definirFechaSubida(hecho);
        String nombreCiudad = obtenerNombreCiudad(hecho.getCiudadId());
        String nombreProvincia = obtenerNombreProvincia(hecho.getCiudadId());
        String nombreUsuario = nombreUsuario(hecho.getPropietarioId());
        return new HechoOutputDTO(Objects.toString(hecho.getIdentificador()), hecho.getTitulo(), hecho.getDescripcion(),
                categoria.getNombre(), hecho.getLatitud(), hecho.getLongitud(),
                hecho.getFechaAcontecimiento(), fechaSubida, obtenerTipoMultimedia(hecho.getContenidoMultimedia()),
                obtenerPathMultimedia(hecho.getContenidoMultimedia()), hecho.getPropietarioId(), nombreUsuario, "DINAMICA", nombreCiudad, nombreProvincia);
    }

    private String nombreUsuario(Long idUsuario)
    {
        try {
            Usuario usuario = obtenerUsuarioRepo(idUsuario);
            return usuario.getNombre() + " " + usuario.getApellido() + " - Id: " + idUsuario;
        } catch(ServiceValidationException s)
        {
            return "Usuario anónimo";
        }
    }

    private String obtenerNombreCiudad(Long ciudadId){
        Ciudad ciudad = ciudadRepositoryNEW.findById(ciudadId).orElse(null);
        if(Objects.isNull(ciudad) )
        {
            return "";
        }
        return ciudad.getNombre();
    }

    private String obtenerNombreProvincia(Long ciudadId){
        Ciudad ciudad = ciudadRepositoryNEW.findById(ciudadId).orElse(null);
        if(Objects.isNull(ciudad) )
        {
            return "";
        }
        Provincia provincia = ciudad.getProvincia();
        return provincia.getNombre();
    }

    private Coordenada gestionarCoordenada(Double latitud, Double longitud,Long ciudadId) {
        Coordenada coordenada = new Coordenada();
        if( Objects.isNull(latitud) && Objects.isNull(longitud) ) {
            Ciudad ciudad = obtenerCiudadRepo(ciudadId);
            coordenada.setLatitud(ciudad.getLatitud());
            coordenada.setLongitud(ciudad.getLongitud());
        } else {
            coordenada.setLatitud(latitud);
            coordenada.setLongitud(longitud);
        }
        return coordenada;
    }

    private ModificacionOutputDTO modificacionToDTO(ModificacionHecho modificacion, Hecho hecho, Long propietarioId) {
        String usuarioInfo = nombreUsuario(propietarioId);
        Categoria categoria = categoriaRepository.findById(modificacion.getNuevaCategoriaId()).orElse(null);
        String nombreCategoria = (categoria != null) ? categoria.getNombre() : null;
        LocalDate fechaConfirmacion = (modificacion.getFechaConfirmacion() != null)
                ? modificacion.getFechaConfirmacion().toLocalDate()
                : null;

        return new ModificacionOutputDTO(
                usuarioInfo,
                modificacion.getIdentificador(),
                modificacion.getNuevoTitulo(),
                modificacion.getNuevaDescripcion(),
                modificacion.getNuevaCategoriaId(),
                nombreCategoria,
                modificacion.getNuevaLatitud(),
                modificacion.getNuevaLongitud(),
                modificacion.getNuevaCiudadId(),
                modificacion.getNuevaFechaAcontecimiento(),
                fechaConfirmacion,
                obtenerTipoMultimedia(modificacion.getNuevaMultimedia()),
                obtenerPathMultimedia(modificacion.getNuevaMultimedia())
        );
    }

    private HechoFuenteInputDTO hechoAAgregador(Hecho hecho)
    {
        Categoria categoria = obtenerCategoriaRepo(hecho.getCategoriaId());
        String fuenteString = obtenerFuente(hecho.getFuenteOrigen());
        String tipoMultimedia = obtenerTipoMultimedia(hecho.getContenidoMultimedia());
        String pathMultimedia = obtenerPathMultimedia(hecho.getContenidoMultimedia());
        LocalDate fechaSubida = definirFechaSubida(hecho);
        String obtencionSugerencia = gestionarSugerencia(hecho);
        List<ModificacionFuenteInputDTO> modificaciones = modificacionesAAgregador(hecho.getModificaciones());
        HechoFuenteInputDTO toRet = new HechoFuenteInputDTO(hecho.getIdentificador(), hecho.getTitulo(), hecho.getDescripcion(),
                hecho.getCategoriaId(), categoria.getNombre(), hecho.getLatitud(), hecho.getLongitud(),
                hecho.getCiudadId(), hecho.getFechaAcontecimiento(), hecho.getFechaCarga(),
                fechaSubida,
                tipoMultimedia, pathMultimedia,
                hecho.getPropietarioId(),
                fuenteString, "DINAMICA",
                modificaciones,
                hecho.getAdministradorAceptorId(),
                hecho.getCantidadDeCambios(),
                hecho.estadoActual().toString(),
                obtencionSugerencia);
        return toRet;
    }

    private String gestionarSugerencia(Hecho hecho) {
        if( hecho.estadoActual() == Estado.SUGERENCIA )
        {
            return hecho.obtenerSugerencia();
        }
        return "";
    }

    private ModificacionListOutputDTO modificacionToListDTO(ModificacionHecho modificacion, Long propietarioId) {

        // 1. Obtener los datos necesarios
        String usuarioInfo = nombreUsuario(propietarioId);

        // 2. Mapear y devolver solo los 3 campos esenciales
        return new ModificacionListOutputDTO(
                modificacion.getIdentificador(), // 1. identificador
                modificacion.getHecho().getTitulo(),   // 2. TituloOrigen
                usuarioInfo                      // 3. usuarioInfo
        );
    }

    public List<ModificacionListOutputDTO> obtenerHechosModificados(){
        return modificacionHechoRepositoryNEW.findByPendiente()
                .stream()
                .filter(modificacion -> modificacion.getHecho() != null && modificacion.getHecho().estadoActual() != Estado.PENDIENTE)
                .map(modificacion -> {
                    Hecho hechoAsociado = modificacion.getHecho();
                    Long idPropietario = hechoAsociado.getPropietarioId();

                    return modificacionToListDTO(modificacion,idPropietario);
                })
                .toList();
    }

    public ModificacionDetalleOutputDTO obtenerDetalleModificaion(Long modificacionId) {
        return modificacionHechoRepositoryNEW.findById(modificacionId)
                .map(this::crearDTOComparacion)
                .orElseThrow(() -> new RuntimeException("Solicitud de modificación ID " + modificacionId + " no encontrada."));
    }


    private ModificacionDetalleOutputDTO crearDTOComparacion(ModificacionHecho modificacion) {

        Hecho hechoOriginal = modificacion.getHecho();

        ModificacionDetalleOutputDTO dto = new ModificacionDetalleOutputDTO();

        // Obtenemos el ID del propietario del hecho original para buscar el nombre del proponente.
        Long propietarioId = hechoOriginal.getPropietarioId();

        String nombreProponente = (propietarioId != null)
                ? nombreUsuario(propietarioId)
                : "[Usuario Desconocido / ID Nulo]";

        dto.setHechoId(hechoOriginal.getIdentificador());
        dto.setPropuestaPorUsuario(nombreProponente);

        // 2. Comparación campo por campo

        // Título
        String nuevoTitulo = modificacion.getNuevoTitulo();
        // Verificar si la cadena tiene contenido significativo (no nula y no vacía)
        boolean tieneContenido = nuevoTitulo != null && !nuevoTitulo.trim().isEmpty();
        dto.setTitulo(new ModificacionDetalleCompOutputDTO(
                hechoOriginal.getTitulo(),
                tieneContenido ? nuevoTitulo : null
        ));

        // Descripción
        String nuevaDescripcion = modificacion.getNuevaDescripcion();
        boolean tieneDescripcion = nuevaDescripcion != null && !nuevaDescripcion.trim().isEmpty();
        dto.setDescripcion(new ModificacionDetalleCompOutputDTO(
                hechoOriginal.getDescripcion(),
                tieneDescripcion ? nuevaDescripcion : null
        ));

        // Categoría
        Categoria categoriaOriginal = null;
        if(hechoOriginal.getCategoriaId() != null) {
            categoriaOriginal = categoriaRepository.findById(hechoOriginal.getCategoriaId()).orElse(null);
        }

        Categoria categoriaPropuesta = null;
        if(modificacion.getNuevaCategoriaId() != null) {
            categoriaPropuesta = categoriaRepository.findById(modificacion.getNuevaCategoriaId()).orElse(null);
        }

        dto.setNombreCategoria(new ModificacionDetalleCompOutputDTO(
                (categoriaOriginal != null) ? categoriaOriginal.getNombre() : null,
                (categoriaPropuesta != null) ? categoriaPropuesta.getNombre() : null
        ));

        // Fecha Acontecimiento
        // Asumimos que los getters de fecha devuelven null de forma segura si el campo no existe.
        dto.setFechaAcontecimiento(new ModificacionDetalleCompOutputDTO(
                hechoOriginal.getFechaAcontecimiento(),
                modificacion.getNuevaFechaAcontecimiento()
        ));

        // Latitud
        dto.setLatitud(new ModificacionDetalleCompOutputDTO(
                hechoOriginal.getLatitud(),
                modificacion.getNuevaLatitud()
        ));

        // Longitud
        dto.setLongitud(new ModificacionDetalleCompOutputDTO(
                hechoOriginal.getLongitud(),
                modificacion.getNuevaLongitud()
        ));

        // Ciudad

        // Lógica de Ciudad Original
        Ciudad ciudadOriginal = null;
        if (hechoOriginal.getCiudadId() != null) {
            // Solo llama a findById si el ID no es null
            ciudadOriginal = ciudadRepositoryNEW.findById(hechoOriginal.getCiudadId()).orElse(null);
        }

        // Lógica de Ciudad Propuesta
        Ciudad ciudadPropuesta = null;
        if (modificacion.getNuevaCiudadId() != null) {
            // Solo llama a findById si el ID no es null
            ciudadPropuesta = ciudadRepositoryNEW.findById(modificacion.getNuevaCiudadId()).orElse(null);
        }

        // Configuración del DTO de Comparación
        dto.setNombreCiudad(new ModificacionDetalleCompOutputDTO(
                (ciudadOriginal != null) ? ciudadOriginal.getNombre() : null,
                (ciudadPropuesta != null) ? ciudadPropuesta.getNombre() : null
        ));

        System.out.println("ciudad: "+ dto.getNombreCiudad());

        ContenidoMultimedia cmOriginal = hechoOriginal.getContenidoMultimedia();
        ContenidoMultimedia cmPropuesto = modificacion.getNuevaMultimedia();

        //Obtener el Path/Contenido de forma segura
        String contenidoOriginal = (cmOriginal != null) ? cmOriginal.getContenido() : null;
        String contenidoPropuesto = (cmPropuesto != null) ? cmPropuesto.getContenido() : null;

        // Path Multimedia
        dto.setPathMultimedia(new ModificacionDetalleCompOutputDTO(
                contenidoOriginal,
                contenidoPropuesto
        ));
        //tipo multimedia
        dto.setTipoMultimedia(new ModificacionDetalleCompOutputDTO(
                (cmOriginal != null) ? obtenerTipoMultimedia(cmOriginal) : null,
                (cmPropuesto != null) ? obtenerTipoMultimedia(cmPropuesto) : null
        ));

        return dto;
    }



    // NOTE: En el DTO de HechoFuenteInputDTO la "fecha de subida" queda definida en fechaModificación,
    // NOTE: pero a veces este es null en el hecho original, por eso lo corregimos acá
    private LocalDate definirFechaSubida(Hecho hecho)
    {
        LocalDate toRet;
        if( Objects.nonNull(hecho.getFechaDeModificacion()) ) {
            toRet = hecho.getFechaDeModificacion();
        } else {
            toRet = hecho.getFechaCarga().toLocalDate();
        }
        return toRet;
    }

    private List<ModificacionFuenteInputDTO> modificacionesAAgregador(List<ModificacionHecho> modificaciones)
    {

        List<ModificacionFuenteInputDTO> ret = new ArrayList<>();
        for(ModificacionHecho modificacion : modificaciones)
        {
            String estado = obtenerEstado(modificacion.getEstado());
            String tipoMultimedia = obtenerTipoMultimedia(modificacion.getNuevaMultimedia());
            String pathMultimedia = obtenerPathMultimedia(modificacion.getNuevaMultimedia());
            ModificacionFuenteInputDTO nuevaModificacion = new ModificacionFuenteInputDTO(modificacion.getIdentificador(), modificacion.getNumeroDeCambio(),
                    modificacion.getNuevoTitulo(), modificacion.getNuevaDescripcion(), modificacion.getNuevaCategoriaId(),
                    modificacion.getNuevaLatitud(), modificacion.getNuevaLongitud(), modificacion.getNuevaCiudadId(),
                    modificacion.getNuevaFechaAcontecimiento(),tipoMultimedia,pathMultimedia, estado,
                    modificacion.getFechaConfirmacion(), modificacion.getAdministradorAceptorId(), modificacion.getSugerencia());
            ret.add(nuevaModificacion);
        }
        return ret;
    }

    private String obtenerEstado(Estado estado)
    {
        switch (estado)
        {
            case RECHAZADO -> {
                return "RECHAZADO";
            }
            case PENDIENTE ->  {
                return "PENDIENTE";
            }
            case APROBADO ->   {
                return "APROBADO";
            }
            case SUGERENCIA ->   {
                return "SUGERENCIA";
            }
            default -> throw new ServiceValidationException("Nuevamente no hay chance de llegar acá, " +
                    "revisar el proceso de asigniación de estado y el metodo para pasarlo a string.");
        }
    }

    private String obtenerFuente(Fuente fuente)
    {
        if (Objects.requireNonNull(fuente) == Fuente.DINAMICA) {
            return "DINAMICA";
        }
        throw new ServiceValidationException("No hay chance que llegue acá, si pasó revisar bien la asignación de la fuente.");
    }

    private String obtenerTipoMultimedia(ContenidoMultimedia contenidoMultimedia)
    {
        if( Objects.isNull(contenidoMultimedia) )
        {
            return "";
        }
        return contenidoMultimedia.getTipo();
    }

    private String obtenerPathMultimedia(ContenidoMultimedia contenidoMultimedia)
    {
        if( Objects.isNull(contenidoMultimedia) )
        {
            return "";
        }
        return contenidoMultimedia.getContenido();
    }

    private void validarEntradasMultimedia(String pathMultimedia, String tipoMultimedia) {
        if (Objects.isNull(pathMultimedia) || Objects.isNull(tipoMultimedia)) {
            throw new ServiceValidationException("¡Al introducir un contenido multimedia se debe incluir tanto tipo como path!");
        }
        if (pathMultimedia.isBlank() || tipoMultimedia.isBlank()) {
            throw new ServiceValidationException("¡Al introducir un contenido multimedia se debe incluir tanto tipo como path!");
        }
        validarTipoMultimedia(tipoMultimedia);
    }

    private void validarTipoMultimedia(String tipo) {
        if (!Objects.equals(tipo, "VIDEO") && !Objects.equals(tipo, "IMAGEN") && !Objects.equals(tipo, "GIF")) {
            throw new ServiceValidationException("El tipo de multimedia es inválido.");
        }
    }
}
