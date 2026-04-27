package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.ExceptionHandlers.ServiceValidationException;
import ar.edu.utn.frba.dds.dtos.input.agregador.SolicitudInputDTO;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import ar.edu.utn.frba.dds.agregador_entities.solicitudes.Solicitud;
import ar.edu.utn.frba.dds.dtos.output.agregador.HechoOutputDTO;
import ar.edu.utn.frba.dds.repositories.agregador.IHechoFuenteRepository;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;
import ar.edu.utn.frba.dds.dtos.output.agregador.SolicitudOutputDTO;
import ar.edu.utn.frba.dds.repositories.agregador.ISolicitudRepositoryNEW;
import ar.edu.utn.frba.dds.agregador_entities.detector_spam.IDetectorDeSpam;
import ar.edu.utn.frba.dds.services.ISolicitudService;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitudService implements ISolicitudService
{
    // Repositorios
    private final IHechoFuenteRepository hechoFuenteRepository;
    private final ISolicitudRepositoryNEW solicitudesRepository;
    private final IDetectorDeSpam detectorDeSpam;
    private final MetodosEnComunServices metodosEnComunServices;

    public SolicitudService(ISolicitudRepositoryNEW solicitudesRepository,
                            IDetectorDeSpam detectorDeSpam,
                            IHechoFuenteRepository hechoFuenteRepository,
                            MetodosEnComunServices metodosEnComunServices)
    {
        this.solicitudesRepository = solicitudesRepository;
        this.hechoFuenteRepository = hechoFuenteRepository;
        this.detectorDeSpam = detectorDeSpam;
        this.metodosEnComunServices = metodosEnComunServices;
    }

    // todos pueden hacerlo
    @Override
    public SolicitudOutputDTO crearSolicitud(SolicitudInputDTO solicitud, Long usuarioId)
    {
        // NOTE: Si llega un usuarioId nulo, se asume que no está registrado. De lo contrario se debe buscar al usuario.
        // NOTE: Esto lo llevé a cabo de esta forma dado que en el enunciado se aclara que una solicitud puede ser creada por una persona registrada o no registrada
        Long idUser;
        if(Objects.isNull(usuarioId)) {
            idUser = metodosEnComunServices.gestionarIdSinUsuario();
        }
        else {
            metodosEnComunServices.obtenerUsuarioRepo(usuarioId);
            idUser = usuarioId;
        }

        Hecho hechoSolicitud = metodosEnComunServices.obtenerHecho(solicitud.getIdentificadorHecho());

        Solicitud nuevaSolicitud = new Solicitud(solicitud.getDescripcion(), idUser, hechoSolicitud);

        if ( detectorDeSpam.esSpam(nuevaSolicitud.getDescripcion()) ) {
            nuevaSolicitud.rechazarSolicitud();
        }

        try {
            solicitudesRepository.save(nuevaSolicitud);
        } catch (Exception e) {
            throw new ServiceValidationException("No se ha podido guardar la solicitud.");
        }

        // NOTE: si se rechaza por spam, entonces este metodo no es válido y por consiguiente se manda una excepcion
        if ( detectorDeSpam.esSpam(nuevaSolicitud.getDescripcion()) ) {
            throw new ServiceValidationException("No se ha podido procesar su solicitud. Inténtelo más tarde.");
        }

        return solicitudADTO(nuevaSolicitud);
    }


    // Lo dejamos público -> Hay que ver más adelante las validaciones
    @Override
    public List<SolicitudOutputDTO> obtenerSolicitudes()
    {
        List<Solicitud> listaDeSolicitudes = solicitudesRepository.obtenerSolicitudesPendientes();
        return listaDeSolicitudes.stream().map(this::solicitudADTO).collect(Collectors.toList());
    }


    //Los hice para que reciba solo ID
    @Override
    @Transactional("agregadorTransactionManager")
    public void aceptarSolicitud(Long idSolicitud, Long administradorId) {
        System.out.println("Solucitud " + idSolicitud + " admin:"+ administradorId);
        Usuario administradorActual = metodosEnComunServices.obtenerAdministrador(administradorId);
        System.out.println("Solucitud");
        Solicitud solicitudAAceptar = obtenerSolicitud(idSolicitud);
        System.out.println("Solucitud que llego de cliente: " + solicitudAAceptar);
        Hecho hechoAOcultar = solicitudAAceptar.getHecho();

        System.out.println("Hecho a eliminar de cliente: " + hechoAOcultar);

        solicitudAAceptar.aceptarSolicitud(administradorActual);

        hechoAOcultar.ocultar();

        System.out.println("Ocultamos el hecho");

        // NOTE: no hacemos try catch porque @Transactional lo gestiona
        solicitudesRepository.save(solicitudAAceptar);

        hechoFuenteRepository.save(hechoAOcultar);

        System.out.println("Se guardó todo bien");
    }

    @Override
    public List<Object[]> obtenerSolicitudes(Long idUsuario) {
        return solicitudesRepository.obtenerSolicitudes(idUsuario);
    }

    @Override
    public void rechazarSolicitud(Long idSolicitud, Long administradorId){
        Usuario administradorActual = metodosEnComunServices.obtenerAdministrador(administradorId);

        Solicitud solicitudARechazar = obtenerSolicitud(idSolicitud);

        solicitudARechazar.rechazarSolicitud(administradorActual);

        try{
            solicitudesRepository.save(solicitudARechazar);
        } catch (Exception e) {
            throw  new ServiceValidationException("No se ha podido procesar su solicitud.");
        }
    }

    /*
    @Override
    public void aceptarSolicitudes(List<Long> solicitudesId, Long administradorId)
    {
        // Validamos permiso
        metodosEnComunServices.obtenerAdministrador(administradorId);

        // Obtenemos al administrador
        Usuario administradorActual = usuariosRepository.findById(administradorId).orElse(null);
        for(Long solicitud : solicitudesId)
        {
            Solicitud solicitudAAceptar = solicitudesRepository.findById(solicitud).orElse(null);
            Hecho aOcultar = solicitudAAceptar.getHecho();
            solicitudAAceptar.aceptarSolicitud(administradorActual);
            aOcultar.ocultar();
        }
    }

    @Override
    public void rechazarSolicitudes(List<Long> solicitudesId, Long administradorId)
    {
        // Validar permiso
        metodosEnComunServices.obtenerAdministrador(administradorId);

        // Obtenemos al administrador
        Usuario administradorActual = usuariosRepository.findById(administradorId).orElse(null);

        for(Long solicitud : solicitudesId)
        {
            Solicitud solicitudARechazar = solicitudesRepository.findById(solicitud).orElse(null);
            solicitudARechazar.rechazarSolicitud(administradorActual);
        }
    }
     */

    public SolicitudOutputDTO solicitudADTO(Solicitud solicitud)
    {
        HechoOutputDTO hechoOutputDTO = metodosEnComunServices.hechoADTO(solicitud.getHecho());

        Long idDenunciante;
        String nombreDenunciante;

        try{
            Usuario usuarioDenunciante = metodosEnComunServices.obtenerUsuarioRepo(solicitud.getContribuyente());
            idDenunciante = solicitud.getContribuyente();
            nombreDenunciante = usuarioDenunciante.getNombre() + " " + usuarioDenunciante.getApellido();
        } catch(ServiceValidationException s)
        {
            idDenunciante = metodosEnComunServices.gestionarIdSinUsuario();
            nombreDenunciante = metodosEnComunServices.gestionarNombreSinUsuario();
        }

        return new SolicitudOutputDTO(solicitud.getIdentificador(), solicitud.getDescripcion(),
                hechoOutputDTO, solicitud.getEstado().toString(),  idDenunciante, nombreDenunciante);
    }

    public Solicitud obtenerSolicitud(Long idSolicitud)
    {
        Solicitud toRet = solicitudesRepository.obtenerSolicitudPendiente(idSolicitud);
        if( Objects.isNull(toRet) )
        {
            throw new ServiceValidationException("La solicitud buscada no existe.");
        }
        return toRet;
    }
}
