package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.entities.dtos.input.HechoInputDTO;
import ar.edu.utn.frba.dds.entities.dtos.input.SolicitudInputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.HorarioOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.ProvinciaOutputDTO;
import ar.edu.utn.frba.dds.services.IEstadisticasService;
import ar.edu.utn.frba.dds.services.IGeorefService;
import ar.edu.utn.frba.dds.services.IManejadorCSVService;
import ar.edu.utn.frba.dds.services.IWebClientService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstadisticasService implements IEstadisticasService {

    private final IManejadorCSVService manejadorCSVService;
    private final WebClient webClientService;

    public EstadisticasService(IManejadorCSVService manejadorCSVService, WebClient.Builder webClientBuilder,
                               @Value("http://localhost:8090") String clienteUrl) {

        this.webClientService = webClientBuilder
                .baseUrl(clienteUrl + "/api/publico")
                .build();
        
        this.manejadorCSVService = manejadorCSVService;
    }

    //Mayor cantidad de hechos reportados por coleccion
    /*
    @Override
    public ProvinciaOutputDTO obtenerProvinciaPorColeccion(String handle_coleccion) {
        Mono<List<HechoInputDTO>> ListadeHechos = webClientService.obtenerHechos(handle_coleccion);
        return obtenerProvinciaConMasHechos(ListadeHechos);
    }
        @Override
    public ProvinciaOutputDTO obtenerProvinciaPorCategoria(Long idCategoria) {
        return null;
    }

    @Override
    public HorarioOutputDTO obtenerHorarioConMasHechos(Long idCategoria) {
        return null;
    }


*/

    //TODO: Pido las colecciones al agregador, hago los calculos y lo pusheo a la DB
    @Scheduled(cron = "0 0 0 * * ?")
    public void updateDB() {
        //webClientService.obtenerColecciones(); guardo en la DB
        //webClientService.obtenerHechos(handle_coleccion);
        //webClientService.obtenerSolicitudes();
        //webClientService.obtenerCategorias();
    }


    //TODO
    @Override
    public byte[] obtenerCSVDeColecciones(){
        return null;
              //TODO:manejadorCSVService.exportarColeccionesACsv();
    }

    //TODO
    @Override
    public byte[] obtenerCSVDeCategorias(){
        return null;
                //TODO:manejadorCSVService.exportarCategoriasACsv();
    }

    @Override
    public String obtenerCategoriaConMasHechos() {
        try {
            return webClientService.get()
                    .uri("/categorias/categoriaConMasHechos")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener la categoría con más hechos: " + e.getMessage());
        }
    }


    @Override
    public long obtenerCantidadDeApariciones() {
        try {
            return webClientService.get()
                    .uri("/categorias/categoriaConMasHechos/apariciones")
                    .retrieve()
                    .bodyToMono(Long.class)
                    .blockOptional()
                    .orElse(0L);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener la cantidad de apariciones: " + e.getMessage());
        }
    }

    @Override
    public String diaConMasHechos(long categoriaId) {
        try {
            return webClientService.get()
                    .uri("/categorias/" + categoriaId + "/diaConMasHechos")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener el día con más hechos: " + e.getMessage());
        }
    }


    @Override
    public long cantidadHechosEnEseDia(long categoriaId) {
        try {
            return webClientService.get()
                    .uri("/categorias/" + categoriaId + "/diaConMasHechos/apariciones")
                    .retrieve()
                    .bodyToMono(Long.class)
                    .blockOptional()
                    .orElse(0L);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener las apariciones del día: " + e.getMessage());
        }
    }


    @Override
    public long cantidadDeSolicitudesSpam() {
        try {
            return webClientService.get()
                    .uri("/solicitudes/spam/cantidad")
                    .retrieve()
                    .bodyToMono(Long.class)
                    .blockOptional()
                    .orElse(0L);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener la cantidad de solicitudes spam: " + e.getMessage());
        }
    }


/*
    public ProvinciaOutputDTO obtenerProvinciaConMasHechos(Mono<List<HechoInputDTO>> listaDeHechosMono) {
        List<HechoInputDTO> hechos = listaDeHechosMono.block();
        //Hay hechos?
        if (hechos == null || hechos.isEmpty()) {
            return new ProvinciaOutputDTO("No hay hechos", 0);
        }
        Map<String, Integer> conteoProvincias = new HashMap<>();
        for (HechoInputDTO hecho : hechos) {
            if (hecho.getLatitud() != null && hecho.getLongitud() != null) {
                try {
                    String provincia = georefService.obtenerProvinciaPorCoordenadas(
                            hecho.getLatitud(),
                            hecho.getLongitud()
                    ).block();
                    if (provincia != null && !"Desconocido".equals(provincia)) {
                        conteoProvincias.put(provincia, conteoProvincias.getOrDefault(provincia, 0) + 1);
                    }
                } catch (Exception e) {
                    System.err.println("Error obteniendo provincia para hecho: " + e.getMessage());
                }
            }
        }
        if (conteoProvincias.isEmpty()) {
            return new ProvinciaOutputDTO("No se encontraron provincias", 0);
        }
        Map.Entry<String, Integer> provinciaMax = null;
        for (Map.Entry<String, Integer> entry : conteoProvincias.entrySet()) {
            if (provinciaMax == null || entry.getValue() > provinciaMax.getValue()) {
                provinciaMax = entry;
            }
        }
        return new ProvinciaOutputDTO(provinciaMax.getKey(), provinciaMax.getValue());
    }

    public Mono<Integer> contarRechazadosSpam(Mono<List<SolicitudInputDTO>> solicitudesMono) {
        return solicitudesMono
                .map(listaSolicitudes -> {
                    int contador = 0;
                    for (SolicitudInputDTO solicitud : listaSolicitudes) {
                        if ("RECHAZADOSPAM".equals(solicitud.getEstado())) {
                            contador++;
                        }
                    }
                    return contador;
                });
    }
    */
}
