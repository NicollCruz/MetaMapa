package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.ExceptionHandlers.ServiceValidationException;
import ar.edu.utn.frba.dds.agregador_entities.criterios.Criterio;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Fuente;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import ar.edu.utn.frba.dds.dtos.input.agregador.CategoriaInputDTO;
import ar.edu.utn.frba.dds.dtos.output.agregador.*;
import ar.edu.utn.frba.dds.repositories.agregador.IColeccionRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.agregador.IFuenteRepository;
import ar.edu.utn.frba.dds.repositories.agregador.IHechoFuenteRepository;
import ar.edu.utn.frba.dds.repositories.agregador.ISolicitudRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.comun.ICiudadRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.comun.IProvinciaRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.comun.IUsuarioRepositoryNEW;
import ar.edu.utn.frba.dds.services.implementacion.clientes.ClienteFuenteDinamica;
import ar.edu.utn.frba.dds.usuarios_entities.Categoria;
import ar.edu.utn.frba.dds.repositories.comun.ICategoriaRepositoryNEW;
import ar.edu.utn.frba.dds.services.IAgregadorService;
import ar.edu.utn.frba.dds.usuarios_entities.ubicaciones.Ciudad;
import ar.edu.utn.frba.dds.usuarios_entities.ubicaciones.Provincia;
import org.reflections.Reflections;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class AgregadorServices implements IAgregadorService {

    private final ICategoriaRepositoryNEW categoriaRepository;
    private final IHechoFuenteRepository hechoFuenteRepository;
    private final IColeccionRepositoryNEW coleccionRepositoryNEW;
    private final IProvinciaRepositoryNEW provinciaRepository;
    private final ICiudadRepositoryNEW ciudadRepository;
    private final IUsuarioRepositoryNEW usuariosRepository;
    private final ISolicitudRepositoryNEW solicitudRepository;
    private final IFuenteRepository fuenteRepository;
    private final ClienteFuenteDinamica clienteFuenteDinamica;
    private final MetodosEnComunServices metodosEnComunServices;

    public AgregadorServices(ICategoriaRepositoryNEW categoriaRepository,
                             IHechoFuenteRepository hechoFuenteRepository,
                             IProvinciaRepositoryNEW iProvinciaRepositoryNEW,
                             ICiudadRepositoryNEW ciudadRepository,
                             IColeccionRepositoryNEW coleccionRepositoryNEW,
                             IUsuarioRepositoryNEW usuariosRepository,
                             ISolicitudRepositoryNEW solicitudRepository,
                             IFuenteRepository fuenteRepository,
                             ClienteFuenteDinamica clienteFuenteDinamica,
                             MetodosEnComunServices metodosEnComunServices) {
        this.categoriaRepository = categoriaRepository;
        this.hechoFuenteRepository = hechoFuenteRepository;
        this.coleccionRepositoryNEW = coleccionRepositoryNEW;
        this.provinciaRepository = iProvinciaRepositoryNEW;
        this.fuenteRepository = fuenteRepository;
        this.ciudadRepository = ciudadRepository;
        this.usuariosRepository = usuariosRepository;
        this.solicitudRepository = solicitudRepository;
        this.clienteFuenteDinamica = clienteFuenteDinamica;
        this.metodosEnComunServices = metodosEnComunServices;
    }

    // Cambié el nombre de 'retornarTodosLosHechos' a 'retornarHechos'
// porque ya no son necesariamente "todos".
    public Page<HechoOutputDTO> retornarHechos(Long idOrigen, String fuenteOrigen, Pageable pageable) {
        Fuente fuenteEnum = null;
        if (fuenteOrigen != null && !fuenteOrigen.isBlank()) {
            try {
                fuenteEnum = Fuente.valueOf(fuenteOrigen);
            } catch (IllegalArgumentException e) {
                System.out.println("Fuente inválida recibida: " + fuenteEnum);
                throw new ServiceValidationException("La fuente enviada no existe");
            }
        }
        return hechoFuenteRepository.findHechosActivos(idOrigen, fuenteEnum, pageable)
                .map(metodosEnComunServices::hechoADTO);
    }

    public HechoOutputDTO obtenerHechoPorId(Long id){
        Hecho hecho = metodosEnComunServices.obtenerHecho(id);
        return metodosEnComunServices.hechoADTO(hecho);
    }

    @Override
    public Page<HechoOutputDTO> obtenerHechosPorUsuario(Long idUsuario, Pageable pageable){
        metodosEnComunServices.obtenerUsuarioRepo(idUsuario);
        return hechoFuenteRepository.findHechosByIdUsuario(idUsuario, pageable).map(metodosEnComunServices::hechoADTO);
    }

    @Override
    public List<HechoOutputDTO> retornarHechosPorUsuario(Long idUsuario) {
        metodosEnComunServices.obtenerUsuarioRepo(idUsuario);
        return hechoFuenteRepository.findAll().stream().filter(h -> Objects.equals(h.getPropietarioId(), idUsuario))
                .map(metodosEnComunServices::hechoADTO).collect(Collectors.toList());
    }

    @Override
    public List<ColeccionOutputDTO> retornarColeccionesDestacadas()
    {
        return coleccionRepositoryNEW.findTop10ByOrderByIdentificadorDesc().
                stream().map(metodosEnComunServices::coleccionToDTO).collect(Collectors.toList());
    }

    @Override
    public List<HechoOutputDTO> retornarHechosDestacados()
    {
        return hechoFuenteRepository.findTop10ByOrderByIdentificadorDesc().
                stream().map(metodosEnComunServices::hechoADTO).collect(Collectors.toList());
    }


    @Override
    public CategoriaOutputDTO crearCategoria(CategoriaInputDTO categoriaNueva)
    {
        this.validarCategoria(categoriaNueva);

        this.validarCategoriaNoRepetida(categoriaNueva);

        Categoria categoria = new Categoria(categoriaNueva.getNombre());

        categoriaRepository.save(categoria);

        return this.categoriaToDTO(categoria);
    }

    @Override
    public List<CategoriaOutputDTO> listarCategorias(){
        List<Categoria> categorias = categoriaRepository.findAll();
        return categorias.stream().map(this::categoriaToDTO).collect(Collectors.toList());
    }

    private void validarCategoria(CategoriaInputDTO categoriaNueva)
    {
        String nombre = categoriaNueva.getNombre();

        if (nombre.length() < 2) throw new ServiceValidationException("¡El nombre debe tener al menos 2 caracteres!");

        if (nombre.length() > 100) throw new ServiceValidationException("¡El nombre no puede exceder 100 caracteres!");
    }

    private void validarCategoriaNoRepetida(CategoriaInputDTO categoriaNueva)
    {
        Categoria categoriaExistente = categoriaRepository.findByNombreIgnoreCase(categoriaNueva.getNombre()).orElse(null);

        if( categoriaExistente != null )
        {
            throw new ServiceValidationException("¡La categoría ya existe!");
        }
    }

    private CategoriaOutputDTO categoriaToDTO(Categoria categoria) {
        return new CategoriaOutputDTO(categoria.getIdentificador(), categoria.getNombre());
    }

    @Override
    public int obtenerCantidadHechosPendientes(){
        return clienteFuenteDinamica.obtenerHechosPendientes();
    }

    @Override
    public MetricaOutputDTO retornarMetricas(){
        long cantColecciones = coleccionRepositoryNEW.count();
        long cantHechos = hechoFuenteRepository.countHechosNoOcultos();
        long cantUsuarios = usuariosRepository.count();
        long cantSolicitudes = solicitudRepository.obtenerSolicitudesPendientes().size();
        int cantPendientes = this.obtenerCantidadHechosPendientes();

        MetricaOutputDTO metrica = new MetricaOutputDTO();
        metrica.cantidadDeColecciones = cantColecciones;
        metrica.cantidadDeHechos = cantHechos;
        metrica.cantidadDeUsuarios = cantUsuarios;
        metrica.cantidadDeSolicitudesDeEliminacion = cantSolicitudes;
        metrica.cantidadDeHechosPendientesAprobacion = cantPendientes;

        return metrica;
    }

    @Override
    public List<NombreCriterioOutputDTO> obtenerCriterios() {
        Reflections reflections = new Reflections("ar.edu.utn.frba.dds.agregador_entities.criterios");

        Set<Class<? extends Criterio>> subTipos = reflections.getSubTypesOf(Criterio.class);

        return subTipos.stream()
                .map(clase -> {
                    String nombreSimple = clase.getSimpleName();

                    int cantidad = clase.getDeclaredFields().length;

                    return new NombreCriterioOutputDTO(nombreSimple, cantidad);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ProvinciaOutputDTO> obtenerProvincias() {
        return provinciaRepository.findAll().stream().map(this::provinciaToDTO).toList();
    }

    @Override
    public List<CiudadOutputDTO> obtenerCiudades(Long provinciaId) {
        return ciudadRepository.findByProvinciaId(provinciaId).stream().map(this::ciudadToDTO).toList();
    }

    private ProvinciaOutputDTO provinciaToDTO(Provincia provincia) {
        return new ProvinciaOutputDTO(provincia.getId(), provincia.getNombre());
    }

    private CiudadOutputDTO ciudadToDTO(Ciudad ciudad) {
        return new  CiudadOutputDTO(ciudad.getId(), ciudad.getNombre());
    }

    @Override
    public String obtenerCategoriaConMasHechos(){
        return coleccionRepositoryNEW.nombreCategoria();
    }

    @Override
    public Long obtenerCantidadDeApariciones(){
        return coleccionRepositoryNEW.cantidadCategoria();
    }

    @Override
    public String diaConMasHechos(Long categoriaId){
        return coleccionRepositoryNEW.diaConMasHechos(categoriaId);
    }

    @Override
    public Long cantidadHechosEnEseDia(Long categoriaId){
        return coleccionRepositoryNEW.cantidadHechosEnEseDia(categoriaId);
    }

    @Override
    public Long cantidadDeSolicitudesSpam(){
        return solicitudRepository.cantidadDeRechazadosSpam();
    }

    @Override
    public List<FuenteOutputDTO> obtenerFuentes() {
        return fuenteRepository.findAll().stream().map(metodosEnComunServices::fuenteToDTO).toList();
    }

}