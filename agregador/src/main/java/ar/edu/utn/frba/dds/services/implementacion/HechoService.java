package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.ExceptionHandlers.ServiceValidationException;
import ar.edu.utn.frba.dds.agregador_entities.hechos.*;

import ar.edu.utn.frba.dds.dtos.input.agregador.HechoFuenteInputDTO;
import ar.edu.utn.frba.dds.dtos.input.agregador.PageResponseDTO;
import ar.edu.utn.frba.dds.dtos.output.fuenteEstatica.ArchivoCSVOutputDTO;
import ar.edu.utn.frba.dds.repositories.agregador.IFuenteRepository;
import ar.edu.utn.frba.dds.repositories.agregador.IHechoFuenteRepository;
import ar.edu.utn.frba.dds.services.IHechoService;
import ar.edu.utn.frba.dds.services.implementacion.clientes.ClienteFuenteDinamica;
import ar.edu.utn.frba.dds.services.implementacion.clientes.ClienteFuenteEstatica;
import ar.edu.utn.frba.dds.services.implementacion.clientes.ClienteFuenteProxy;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;


import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


@Service
public class HechoService implements IHechoService {

    private final ClienteFuenteProxy clienteFuenteProxy;
    private final ClienteFuenteEstatica clienteFuenteEstatica;
    private final ClienteFuenteDinamica clienteFuenteDinamica;
    private final IHechoFuenteRepository hechoRepository;
    private final IFuenteRepository fuenteRepository;

    private final NormalizadorDeHechos normalizador;

    public HechoService(ClienteFuenteProxy clienteFuenteProxy,
                        ClienteFuenteEstatica clienteFuenteEstatica,
                        ClienteFuenteDinamica clienteFuenteDinamica,
                        IHechoFuenteRepository hechoRepository,
                        IFuenteRepository fuenteRepository,
                        NormalizadorDeHechos normalizador) {
        this.clienteFuenteProxy = clienteFuenteProxy;
        this.clienteFuenteEstatica = clienteFuenteEstatica;
        this.clienteFuenteDinamica = clienteFuenteDinamica;
        this.hechoRepository = hechoRepository;
        this.normalizador = normalizador;
        this.fuenteRepository = fuenteRepository;
    }

    @PostConstruct //NOTE: AGREGAMOS ESTA PARTE -> LUCAS
    @Transactional // NOTE: Apenas se instancia agregador, verificamos si ya existe la fuente dinámica, de lo contrario la guardamos.
    public void asegurarFuenteDinamica() {
        // Creamos una fuente dinámica en la db por si no existe
        Optional<FuenteData> fuenteExistente = fuenteRepository.findByFuenteOrigen(Fuente.DINAMICA);
        if (fuenteExistente.isEmpty()) {
            FuenteData fuenteDinamica = new FuenteData();
            fuenteDinamica.setNombreFuente("DINAMICA");
            fuenteDinamica.setFuenteOrigen(Fuente.DINAMICA);
            fuenteRepository.save(fuenteDinamica);
            System.out.println("LOG: Fuente Dinámica creada por primera vez.");
        }
    }

    /*
    public Mono<Void> asyncHechos(String fuente) {
        String fuenteMinus = fuente.toLowerCase();
        return switch (fuenteMinus) {
            case "estatica" -> sincronizarDesdeEstatica();
            case "dinamica" -> sincronizarDesdeDinamica();
            case "proxy" -> sincronizarDesdeProxy();
            default -> throw new ServiceValidationException("Fuente desconocida: " + fuente);
        };
    }

     */


    @Transactional("agregadorTransactionManager")
    @Scheduled(cron = "*/30 * * * * *") // Cada 30 segundos
    public void sincronizarBaseDeDatos() {

        try {
            sincronizarDesdeDinamica().block();

        } catch (Exception e) {
            //System.out.println(">>> [CRON] Error durante la sincronización: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Transactional("agregadorTransactionManager")
    @Scheduled(cron = "*/59 */9 * * * *") // Cada 10 minutos
    public void sincronizarBaseDeDatosEstaticaProxy() {

        System.out.println("\n>>> [CRON-ESTATICA] Iniciando verificación de sincronización de CSVs..."); // LOG INICIO

        try {
            List<ArchivoCSVOutputDTO> archivosCSV = clienteFuenteEstatica.obtenerArchivosCSV().block();

            if (archivosCSV == null || archivosCSV.isEmpty()) {
                System.out.println(">>> [CRON-ESTATICA] No se encontraron archivos CSV en la fuente estática o retornó null.");
                return;
            }

            System.out.println(">>> [CRON-ESTATICA] Se encontraron " + archivosCSV.size() + " archivos CSV. Procesando uno por uno...");

            for (ArchivoCSVOutputDTO archivo : archivosCSV) {
                String nombreArchivo = archivo.getNombre();
                Long idArchivo = archivo.getIdentificador();

                System.out.println("   > [CSV: " + nombreArchivo + " (ID: " + idArchivo + ")] Consultando metadatos...");

                Mono<PageResponseDTO> responseEstatica = clienteFuenteEstatica.obtenerHechosPorCSV(idArchivo, 0, 1);
                PageResponseDTO response = responseEstatica.block();

                if (response == null) {
                    System.err.println("   ! [ERROR] La respuesta del cliente estática fue NULL para el archivo: " + nombreArchivo);
                    continue;
                }

                long cantidadElementosCSV = response.getTotalElements();

                // Logueamos lo que encontramos remoto
                // System.out.println("     - Total registros en CSV remoto: " + cantidadElementosCSV);

                // Consultamos la BD local
                int cantidadGuardados = hechoRepository.findByFuenteOrigenAndNombreFuente(Fuente.ESTATICA, nombreArchivo).size();

                // Logueamos lo que tenemos local
                System.out.println("     - Comparativa: [CSV Remoto: " + cantidadElementosCSV + "] vs [BD Local: " + cantidadGuardados + "]");

                if (cantidadElementosCSV != cantidadGuardados) {
                    System.out.println("     ! [ACCION] Diferencia detectada. Sincronizando archivo completo...");

                    sincronizarDesdeEstatica(idArchivo).block();

                    System.out.println("     V [OK] Sincronización finalizada para: " + nombreArchivo);
                } else {
                    System.out.println("     = [SKIP] El archivo ya está sincronizado. Saltando...");
                }
            }

            System.out.println(">>> [CRON-ESTATICA] Ciclo finalizado correctamente.\n");

        } catch (Exception e) {
            System.err.println("!!! [CRON-ESTATICA] Error crítico durante la ejecución:");
            e.printStackTrace();
        }
    }

    @Transactional("agregadorTransactionManager")
    @Scheduled(cron = "0 49 17 * * *") // Cada 10 minutos
    public void sincronizarProxy() {
        try {
            System.out.println("¡¡¡!!! [PROXY_SINCRONIZATION] Empezamos a sincronizar PROXY");
            sincronizarDesdeProxy().block();
            System.out.println("¡¡¡!!! [PROXY_SINCRONIZATION] La sincronización a finalizado");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Mono<Void> sincronizarDesdeEstatica(Long idCSV) {
        int size = 100;
        return clienteFuenteEstatica.obtenerHechosPorCSV(idCSV,0, size)
                .flatMapMany(firstPage -> {
                    int totalPages = (int) firstPage.getTotalPages();
                    return Flux.range(0, totalPages)
                            .concatMap(page ->
                                            Mono.delay(Duration.ofSeconds(3))
                                                    .then(clienteFuenteEstatica.obtenerHechosPorCSV(idCSV, page, size))
                                                    .flatMapMany(p -> {
                                                        if (!p.getHechos().isEmpty()) { // NOTE: AGREGAMOS ESTA PARTE -> LUCAS
                                                            String nombreF = p.getHechos().get(0).getTipo();
                                                            registrarFuenteSiNoExiste(nombreF, Fuente.ESTATICA);
                                                        }
                                                        return Flux.fromIterable(p.getHechos());
                                                    })
                                                    .concatMap(this::dtoAHecho)
                                                    .collectList()
                                                    .flatMapMany(hechosNuevos ->
                                                            Mono.fromCallable(hechoRepository::obtenerHechosEstatica)  // List<Hecho> (bloqueante)
                                                                    .subscribeOn(Schedulers.boundedElastic())
                                                                    .flatMapMany(hechosExistentes -> {

                                                                        List<Hecho> noRepetidos = hechosNuevos.stream()
                                                                                .filter(nuevo -> hechosExistentes.stream()
                                                                                        .noneMatch(existente -> existente.esIgualPorAtributosClave(existente, nuevo)))
                                                                                .toList();
                                                                        return Flux.fromIterable(noRepetidos);
                                                                    })
                                                    )
                                                    .buffer()
                                                    .flatMap(lote ->
                                                            Mono.fromCallable(() -> {
                                                                        if (!lote.isEmpty()) {
                                                                            hechoRepository.saveAll(lote);
                                                                            //System.out.println("  > ¡Guardado exitoso en BD!"); // Log confirmación guardado
                                                                        } else {
                                                                            //System.out.println("  > Nada que guardar en esta página.");
                                                                        }
                                                                        return true;
                                                                    })
                                                            //hechoRepository.saveAll(lote)) // lote ya es List<Hecho>
                                                                    .subscribeOn(Schedulers.boundedElastic())
                                                                    .thenMany(Flux.empty())
                                                    )
                            );
                })
                .then();
    }

    private void actualizarDatosHecho(Hecho existente, Hecho nuevo) {
        existente.setTitulo(nuevo.getTitulo());
        existente.setDescripcion(nuevo.getDescripcion());
        existente.setCategoriaId(nuevo.getCategoriaId());
        existente.setLatitud(nuevo.getLatitud());
        existente.setLongitud(nuevo.getLongitud());
        existente.setCiudadId(nuevo.getCiudadId());
        existente.setFechaAcontecimiento(nuevo.getFechaAcontecimiento());

        existente.setContenidoMultimedia(nuevo.getContenidoMultimedia());

        if (nuevo.getModificaciones() != null) {
            if (existente.getModificaciones() == null) {
                existente.inicializarLista();
            }

            existente.vaciarModificaciones();

            existente.getModificaciones().addAll(nuevo.getModificaciones());

            existente.getModificaciones().forEach(mod -> mod.setHecho(existente));
        }

        existente.setCantidadDeCambios(nuevo.getCantidadDeCambios());
    }


    public Mono<Void> sincronizarDesdeDinamica() {
        int size = 100;

        return clienteFuenteDinamica.obtenerPaginaHechos(0, size)
                .flatMapMany(firstPage -> {
                    int totalPages = (int) firstPage.getTotalPages();
                    //System.out.println(">>> Total de páginas detectadas: " + totalPages); // Log total paginas

                    return Flux.range(0, totalPages)
                            .concatMap(page -> {
                                // Log antes de pedir la página
                                //System.out.println("\n--- Procesando Página " + page + " de " + totalPages + " ---");

                                return Mono.delay(Duration.ofSeconds(3))
                                        .then(clienteFuenteDinamica.obtenerPaginaHechos(page, size))
                                        .flatMapMany(p -> {
                                            //System.out.println("  > Datos crudos recibidos de API: " + p.getHechos().size()); // Log cantidad recibida
                                            return Flux.fromIterable(p.getHechos());
                                        })
                                        .concatMap(this::dtoAHechoDinamica)
                                        .collectList()
                                        .flatMapMany(hechosNuevos ->
                                                Mono.fromCallable(hechoRepository::obtenerHechosDinamica)  // List<Hecho> (bloqueante)
                                                        .subscribeOn(Schedulers.boundedElastic())
                                                        .flatMapMany(hechosExistentes -> {

                                                            List<Hecho> hechosParaGuardar = new ArrayList<>();

                                                            for (Hecho nuevo : hechosNuevos) {
                                                                Hecho existente = hechosExistentes.stream()
                                                                        .filter(h -> h.mismoHecho(nuevo.getIdOrigen(), nuevo.getFuenteOrigen()))
                                                                        .findFirst()
                                                                        .orElse(null);

                                                                if (existente != null) {
                                                                    if (!existente.esIgualPorAtributosClave(existente, nuevo)) {


                                                                        // Copiamos los datos nuevos sobre la instancia existente (que tiene el ID de BBDD)
                                                                        actualizarDatosHecho(existente, nuevo);

                                                                        hechosParaGuardar.add(existente);
                                                                    }
                                                                } else {
                                                                    // CASO: No existe -> CREAR

                                                                    hechosParaGuardar.add(nuevo);
                                                                }
                                                            }
                                                            return Flux.fromIterable(hechosParaGuardar);
                                                        })
                                        )
                                        .buffer()
                                        .flatMap(lote ->
                                                Mono.fromCallable(() -> {
                                                            if (!lote.isEmpty()) {
                                                                hechoRepository.saveAll(lote);
                                                                //System.out.println("  > ¡Guardado exitoso en BD!"); // Log confirmación guardado
                                                            } else {
                                                                //System.out.println("  > Nada que guardar en esta página.");
                                                            }
                                                            return true;
                                                        })
                                                        .subscribeOn(Schedulers.boundedElastic())
                                                        .thenMany(Flux.empty())
                                        );
                            });
                })
                .then();
    }

    public Mono<Void> sincronizarDesdeProxy() {
        int size = 100;

        return clienteFuenteProxy.obtenerPaginaHechos(0, size, null, null, null, null, null, null)
                .flatMapMany(firstPage -> {
                    int totalPages = (int) firstPage.getTotalPages();
                    return Flux.range(0, totalPages)
                            .concatMap(page ->
                                    Mono.delay(Duration.ofSeconds(3))
                                            .then(clienteFuenteProxy.obtenerPaginaHechos(page, size, null, null, null, null, null, null))
                                            .flatMapMany(p ->{
                                                if (!p.getHechos().isEmpty()) { //NOTE: AGREGAMOS ESTA PARTE -> LUCAS
                                                    String nombreF = p.getHechos().get(0).getTipo();
                                                    registrarFuenteSiNoExiste(nombreF, Fuente.PROXY);
                                                }
                                                return Flux.fromIterable(p.getHechos());
                                            })
                                            .concatMap(this::dtoAHecho)
                                            .collectList()
                                            .flatMapMany(hechosNuevos ->
                                                    Mono.fromCallable(hechoRepository::obtenerHechosProxy)
                                                            .subscribeOn(Schedulers.boundedElastic())
                                                            .flatMapMany(hechosExistentes -> {
                                                                List<Hecho> noRepetidos = hechosNuevos.stream()
                                                                        .filter(nuevo -> hechosExistentes.stream()
                                                                                .noneMatch(existente -> existente.esIgualPorAtributosClave(existente, nuevo)))
                                                                        .toList();
                                                                return Flux.fromIterable(noRepetidos);
                                                            })
                                            )
                                            .buffer()
                                            .flatMap(lote ->
                                                    Mono.fromCallable(() -> hechoRepository.saveAll(lote))
                                                            .subscribeOn(Schedulers.boundedElastic())
                                                            .thenMany(Flux.empty())
                                            )//.doOnNext(hechoRepository::saveAll)
                            );
                })
                .then();
    }

    private Mono<Hecho> dtoAHechoDinamica(HechoFuenteInputDTO hechoFuenteInputDTO) {
        ContenidoMultimedia contenidoMultimediaNuevo = new ContenidoMultimedia(hechoFuenteInputDTO.getTipoMultimedia(), hechoFuenteInputDTO.getContenidoMultimediaPath());

        Hecho hecho = new Hecho(
                hechoFuenteInputDTO.getIdOrigen(),
                hechoFuenteInputDTO.getTitulo(),
                hechoFuenteInputDTO.getDescripcion(),
                hechoFuenteInputDTO.getCategoriaId(),
                hechoFuenteInputDTO.getLatitud(),
                hechoFuenteInputDTO.getLongitud(),
                hechoFuenteInputDTO.getCiudadId(),
                normalizador.normalizarFecha(hechoFuenteInputDTO.getFechaAcontecimiento()),
                normalizador.normalizarFechaTime(hechoFuenteInputDTO.getFechaCarga()),
                normalizador.normalizarFecha(hechoFuenteInputDTO.getFechaModificacion()),
                contenidoMultimediaNuevo,
                asignarfuente(hechoFuenteInputDTO.getFuente()),
                hechoFuenteInputDTO.getTipo(),
                hechoFuenteInputDTO.getPropietarioId(),
                hechoFuenteInputDTO.getAdministradorAceptorId()
        );

        // Modificaciones
        hecho.setModificaciones(crearListaModificaciones(hechoFuenteInputDTO, hecho));
        hecho.setOculto(false);
        hecho.setCantidadDeCambios(cantCambios(hechoFuenteInputDTO.getFuente(), hechoFuenteInputDTO));
        hecho.setEtiquetaIds(new ArrayList<>());

        return Mono.just(hecho);
    }


    private Mono<Hecho> dtoAHecho(HechoFuenteInputDTO dto) {

        Mono<Long> monoIdCiudad = normalizador.normalizarUbicacion(dto.getLatitud(), dto.getLongitud());

        return monoIdCiudad.map(idCiudad -> {

            ContenidoMultimedia contenidoMultimediaNuevo = new ContenidoMultimedia(dto.getTipoMultimedia(), dto.getContenidoMultimediaPath());

            Hecho hecho = new Hecho(
                    gestionarIdSinOrigen(),
                    dto.getTitulo(),
                    dto.getDescripcion(),
                    normalizador.normalizarCategoria(dto.getCategoria()),
                    dto.getLatitud(),
                    dto.getLongitud(),
                    idCiudad,
                    normalizador.normalizarFecha(dto.getFechaAcontecimiento()),
                    normalizador.normalizarFechaTime(dto.getFechaCarga()),
                    normalizador.normalizarFecha(dto.getFechaModificacion()),
                    contenidoMultimediaNuevo,
                    asignarfuente(dto.getFuente()),
                    dto.getTipo(),
                    dto.getPropietarioId(),
                    dto.getAdministradorAceptorId()
            );

            // Modificaciones
            hecho.setModificaciones(crearListaModificaciones(dto, hecho));
            hecho.setOculto(false);
            hecho.setCantidadDeCambios(cantCambios(dto.getFuente(), dto));
            hecho.setEtiquetaIds(new ArrayList<>());



            return hecho;
        });
    }

    // NOTE: // AGREGAMOS ESTA PARTE // -> LUCAS
    // NOTE: Esto es una especie de caché improvisada para no tener que ir a la base de datos cada vez que llega un nuevo hecho y tener que registrarlo.
    private final Set<String> fuentesRegistradas = ConcurrentHashMap.newKeySet();

    //
    private void registrarFuenteSiNoExiste(String nombre, Fuente tipo) {
        String clave = tipo.name() + ":" + nombre;

        if (!fuentesRegistradas.contains(clave)) {

            boolean existe = fuenteRepository.findByFuenteOrigenAndNombreFuente(tipo, nombre).isPresent();

            if (!existe) {
                FuenteData nueva = new FuenteData();
                nueva.setNombreFuente(nombre);
                nueva.setFuenteOrigen(tipo);
                fuenteRepository.save(nueva);
            }
            // Marcamos en caché para la próxima
            fuentesRegistradas.add(clave);
        }
    }

    private Long gestionarIdSinOrigen() {
        return -1L;
    }

    private Long cantCambios(String fuente, HechoFuenteInputDTO dto) {
        if (fuente.equals("PROXY") || fuente.equals("ESTATICA")) {
            return 1L;
        }else{
            return dto.getCantidadModificaciones();
        }
    }

    private List<ModificacionHecho> crearListaModificaciones(HechoFuenteInputDTO dto,Hecho hecho) {
        List<ModificacionHecho> mods;

        if (dto.getModificaciones() != null && !dto.getModificaciones().isEmpty()) {
            mods = dto.getModificaciones().stream()
                    .map(modDto -> new ModificacionHecho(
                            modDto.getNumeroDeCambio(),
                            modDto.getNuevoTitulo(),
                            modDto.getNuevaDescripcion(),
                            modDto.getNuevaCategoriaId(),
                            modDto.getNuevaLatitud(),
                            modDto.getNuevaLongitud(),
                            modDto.getNuevaCiudadId(),
                            modDto.getNuevaFechaAcontecimiento(),
                            modDto.getNuevoTipoMultimedia(),
                            modDto.getNuevaMultimediaPath(),
                            modDto.getEstado(),
                            modDto.getFechaConfirmacion(),
                            modDto.getAdministradorAceptorId(),
                            modDto.getSugerencia()
                    ))
                    .peek(mod -> mod.setHecho(hecho))
                    .toList();
        } else {
            ModificacionHecho primera = hecho.primeraModificacion();
            mods = List.of(primera);
        }
        return mods;
    }

    private Fuente asignarfuente(String fuente) {
        return switch (fuente.toUpperCase()) {
            case "PROXY" -> Fuente.PROXY;
            case "DINAMICA" -> Fuente.DINAMICA;
            case "ESTATICA" -> Fuente.ESTATICA;
            default -> throw new ServiceValidationException("Tipo de fuente desconocido: " + fuente);
        };
    }
}
