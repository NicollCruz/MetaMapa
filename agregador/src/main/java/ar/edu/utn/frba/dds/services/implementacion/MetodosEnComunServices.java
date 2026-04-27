package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.ExceptionHandlers.DomainValidationException;
import ar.edu.utn.frba.dds.ExceptionHandlers.ServiceValidationException;
import ar.edu.utn.frba.dds.agregador_entities.ValidadorPermisos;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.Coleccion;
import ar.edu.utn.frba.dds.agregador_entities.convertidores.ColeccionAlgoritmoConsensoConverter;
import ar.edu.utn.frba.dds.agregador_entities.criterios.*;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Fuente;
import ar.edu.utn.frba.dds.agregador_entities.hechos.FuenteData;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import ar.edu.utn.frba.dds.dtos.output.agregador.*;
import ar.edu.utn.frba.dds.repositories.agregador.IColeccionRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.agregador.IHechoFuenteRepository;
import ar.edu.utn.frba.dds.repositories.comun.ICategoriaRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.comun.ICiudadRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.comun.IProvinciaRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.comun.IUsuarioRepositoryNEW;
import ar.edu.utn.frba.dds.usuarios_entities.Categoria;
import ar.edu.utn.frba.dds.usuarios_entities.ubicaciones.Ciudad;
import ar.edu.utn.frba.dds.usuarios_entities.ubicaciones.Provincia;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class MetodosEnComunServices {

    private final IUsuarioRepositoryNEW usuariosRepository;
    private final IColeccionRepositoryNEW coleccionesRepository;
    private final ICategoriaRepositoryNEW categoriasRepository;
    private final IHechoFuenteRepository hechoFuenteRepository;
    private final ICiudadRepositoryNEW ciudadRepositoryNEW;
    private final IProvinciaRepositoryNEW provinciasRepository;

    ColeccionAlgoritmoConsensoConverter coleccionAlgoritmoConsensoConverter;
    ValidadorPermisos validarAdministrador;

    public MetodosEnComunServices(IUsuarioRepositoryNEW usuariosRepository,
                                  IColeccionRepositoryNEW coleccionesRepository,
                                  ICategoriaRepositoryNEW categoriasRepository,
                                  IHechoFuenteRepository hechoFuenteRepository,
                                  ICiudadRepositoryNEW ciudadRepositoryNEW,
                                  IProvinciaRepositoryNEW provinciasRepository)
    {
        this.usuariosRepository = usuariosRepository;
        this.coleccionesRepository = coleccionesRepository;
        this.categoriasRepository = categoriasRepository;
        this.hechoFuenteRepository = hechoFuenteRepository;
        this.ciudadRepositoryNEW = ciudadRepositoryNEW;
        this.provinciasRepository = provinciasRepository;
        this.coleccionAlgoritmoConsensoConverter = new ColeccionAlgoritmoConsensoConverter();
        this.validarAdministrador = new ValidadorPermisos();
    }

    public Usuario obtenerAdministrador(Long administradorId)
    {
        if (administradorId== null) {
            throw new DomainValidationException("El ID del administrador no puede ser nulo.");
        }

        Usuario administrador = obtenerUsuarioRepo(administradorId);

        validarAdministrador.validarPermisoSoloAdmin(administrador);

        return administrador;
    }

    public Usuario obtenerUsuarioRepo(Long id) {
        Usuario usuario = usuariosRepository.encontrarUsuarioActivo(id).orElse(null);
        if (usuario == null) {
            throw new ServiceValidationException("El usuario ingresado no existe.");
        }
        return usuario;
    }

    public Categoria obtenerCategoria(Long id) {
        Categoria categoria = categoriasRepository.findById(id).orElse(null);
        if(categoria == null) {
            throw new ServiceValidationException("Categoria no encontrada.");
        }
        return categoria;
    }

    public ColeccionDataInputDTO coleccionAgregadorToDTO (Coleccion coleccion){
        Integer cantHechos = coleccionesRepository.countHechosByColeccionIdAndNoOculto(coleccion.getIdentificador());

        String nombreUsuario;

        try {
            Usuario usuario = obtenerUsuarioRepo(coleccion.getAdministradorCreador());
            nombreUsuario = usuario.getNombre() + " " + usuario.getApellido();
        } catch(ServiceValidationException e){
            nombreUsuario = gestionarNombreSinUsuario();
        }

        return new ColeccionDataInputDTO(
                coleccion.getHandle(),
                coleccion.getTitulo(),
                coleccion.getDescripcion(),
                nombreUsuario,
                cantHechos
        );
    }


    public ColeccionOutputDTO coleccionToDTO(Coleccion coleccion) {
        return coleccionToDTO(coleccion, true); // Por defecto trae todo
    }

    public ColeccionOutputDTO coleccionToDTO(Coleccion coleccion, Boolean incluirHechos) {
        String nombreUsuario;
        Integer cantHechos = coleccionesRepository.countHechosByColeccionIdAndNoOculto(coleccion.getIdentificador());

        //List<HechoOutputDTO> hechosAsoc = incluirHechos ? coleccion.obtenerHechosAsociados().stream().map(this::hechoADTO).toList()
               // : List.of();

        //List<HechoOutputDTO> hechosCons = incluirHechos ? coleccion.obtenerHechosConsensuados().stream().map(this::hechoADTO).toList()
               // : List.of();

        Long idUsuario;

        List<FuenteOutputDTO> fuentes = coleccion.getFuentesAsociadas().stream().map(this::fuenteToDTO).toList();

        try {
            Usuario usuario = obtenerUsuarioRepo(coleccion.getAdministradorCreador());
            idUsuario = usuario.getIdentificador();
            nombreUsuario = usuario.getNombre() + " " + usuario.getApellido();
        } catch(ServiceValidationException e){
            nombreUsuario = gestionarNombreSinUsuario();
            idUsuario = gestionarIdSinUsuario();
        }
        return new ColeccionOutputDTO(
                coleccion.getHandle(),
                coleccion.getTitulo(),
                coleccion.getDescripcion(),
                coleccion.getFuenteOrigen(),
                coleccionAlgoritmoConsensoConverter.convertToDatabaseColumn(coleccion.getAlgoritmoDeConsenso()),
                null,
                null,
                coleccion.getCriterios().stream().map(this::criterioADTO).toList(),
                fuentes,
                idUsuario,
                nombreUsuario,
                cantHechos
        );
    }

    public FuenteOutputDTO fuenteToDTO(FuenteData fuente) {
        return new FuenteOutputDTO(fuente.getId(),
                                   fuente.getNombreFuente(),
                                   fuente.getFuenteOrigen().name());
    }


    public HechoOutputDTO hechoADTO(Hecho hecho) {
        Categoria categoria = obtenerCategoria(hecho.getCategoriaId());
        String nombreCiudad = obtenerNombreCiudad(hecho.getCiudadId());
        String nombreProvincia = obtenerNombreProvincia(hecho.getCiudadId());
        LocalDate fechaSubida = definirFechaSubida(hecho);
        String nombreUsuario;
        Long idUsuario;
        try {
            Usuario usuario = obtenerUsuarioRepo(hecho.getPropietarioId());
            idUsuario = usuario.getIdentificador();
            nombreUsuario = usuario.getNombre() + " " + usuario.getApellido();
        } catch(ServiceValidationException e){
            nombreUsuario = gestionarNombreSinUsuario();
            idUsuario = gestionarIdSinUsuario();
        }
        Long idOrigen = hecho.getIdOrigen();
        if( idOrigen == null ) {
            idOrigen = gestionarIdSinOrigen();
        }
        return new HechoOutputDTO(hecho.getIdentificador(), hecho.getTitulo(), hecho.getDescripcion(), categoria.getNombre(),
                hecho.getLatitud(), hecho.getLongitud(),
                hecho.getFechaAcontecimiento(), fechaSubida, hecho.getContenidoMultimedia().getTipo(),
                hecho.getContenidoMultimedia().getContenido(), idUsuario,
                nombreUsuario, hecho.getFuenteOrigen().toString(), idOrigen.toString(), nombreCiudad, nombreProvincia);
    }

    private Long gestionarIdSinOrigen() {
        return -1L;
    }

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

    public CriterioOutputDTO criterioADTO(Criterio criterio) {
        if (criterio == null) {
            throw new ServiceValidationException("El criterio no puede ser nulo.");
        }

        if (criterio instanceof CriterioCategoria cc) {
            Categoria categoria = obtenerCategoria(cc.getCategoriaId());
            return new CriterioOutputDTO("categoria", cc.getCategoriaId().toString(), categoria.getNombre());
        }

        if (criterio instanceof CriterioDescripcion d) {
            return new CriterioOutputDTO("descripcion", d.getDescripcion(), null);
        }

        if (criterio instanceof CriterioTitulo t) {
            return new CriterioOutputDTO("titulo", t.getTitulo(), null);
        }

        if (criterio instanceof CriterioFecha f) {
            return new CriterioOutputDTO("fecha", f.getFechaDesde().toString(), f.getFechaHasta().toString());
        }

        if (criterio instanceof CriterioFechaCarga fc) {
            return new CriterioOutputDTO("fechacarga", fc.getFechaDesde().toString(), fc.getFechaHasta().toString());
        }

        if (criterio instanceof CriterioUbicacion u) {
            return new CriterioOutputDTO("ubicacion", u.getLatitud().toLowerCase(), u.getLongitud().toLowerCase());
        }

        throw new ServiceValidationException("Tipo de criterio no reconocido: " + criterio.getClass().getSimpleName());
    }

    public Coleccion obtenerYValidarColeccion(String handle) {
        Coleccion toRet = coleccionesRepository.obtenerColeccionPorHandle(handle);

        if (toRet == null) {
            throw new ServiceValidationException("La colección buscada no existe");
        }

        return toRet;
    }

    public Hecho obtenerHecho(Long identificador){
        Hecho toRet = hechoFuenteRepository.obtenerHechoActivo(identificador);

        if( toRet == null){
            throw new ServiceValidationException("El hecho no existe.");
        }

        return toRet;
    }

    public String gestionarNombreSinUsuario()
    {
        return "ANONIMO";
    }

    public Long gestionarIdSinUsuario()
    {
        return -1L;
    }
}
