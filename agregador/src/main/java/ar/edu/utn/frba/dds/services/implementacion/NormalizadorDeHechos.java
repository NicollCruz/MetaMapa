package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.dtos.input.georef.MunicipioInputDTO;
import ar.edu.utn.frba.dds.dtos.input.georef.MunicipioResponseInputDTO;
import ar.edu.utn.frba.dds.services.implementacion.clientes.GeorefClient;
import ar.edu.utn.frba.dds.usuarios_entities.ubicaciones.Ciudad;
import ar.edu.utn.frba.dds.usuarios_entities.ubicaciones.Provincia;
import ar.edu.utn.frba.dds.dtos.input.georef.GeorefResponseInputDTO;
import ar.edu.utn.frba.dds.repositories.comun.ICiudadRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.comun.IProvinciaRepositoryNEW;
import ar.edu.utn.frba.dds.repositories.comun.ICategoriaRepositoryNEW;
import ar.edu.utn.frba.dds.usuarios_entities.Categoria;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.hibernate.service.spi.ServiceException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class NormalizadorDeHechos {

    private final ICategoriaRepositoryNEW categoriaRepository;
    private final IProvinciaRepositoryNEW provinciaRepository;
    private final ICiudadRepositoryNEW ciudadRepository;

    private final GeorefClient georefClient;

    public NormalizadorDeHechos(ICategoriaRepositoryNEW categoriaRepository,
                                GeorefClient georefClient,
                                IProvinciaRepositoryNEW provinciaRepository,
                                ICiudadRepositoryNEW ciudadRepository) {
        this.categoriaRepository = categoriaRepository;
        this.georefClient = georefClient;
        this.provinciaRepository = provinciaRepository;
        this.ciudadRepository = ciudadRepository;
    }

    public Long normalizarCategoria(String nombreOriginal){
        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            return categoriaRepository.findByNombreIgnoreCase("Sin categoría")
                    .map(Categoria::getIdentificador)
                    .orElseThrow(() -> new RuntimeException("Categoría por defecto no encontrada"));
        }
        String nombreNormalizado = quitarAcentos(nombreOriginal.trim().toLowerCase()); //elimina espacios al inicio y final, pasa a minuscula

        // 1. //Busqueda con coincidencia exacta
        Optional<Categoria> exacta = categoriaRepository.findByNombreIgnoreCase(nombreOriginal);
        if (exacta.isPresent()) {
            return exacta.get().getIdentificador();
        }

        // 2. Busqueda con coincidencia difusa
        List<Categoria> todas = categoriaRepository.findAll();
        LevenshteinDistance levenshtein = new LevenshteinDistance();

        Categoria mejorMatch = null;
        double mejorScore = 0.0;

        for (Categoria cat : todas) {
            String nombreCat = quitarAcentos(cat.getNombre().trim().toLowerCase());
            int distancia = levenshtein.apply(nombreCat, nombreNormalizado);
            int largoMax = Math.max(nombreCat.length(), nombreNormalizado.length());

            double similitud = 1.0 - ((double) distancia / largoMax);

            if (similitud >= 0.80 && similitud > mejorScore) {
                mejorScore = similitud;
                mejorMatch = cat;
            }
        }

        if (mejorMatch != null) {
            return mejorMatch.getIdentificador();
        }

        // 3. Crear nueva si no hay match
        Categoria nueva = new Categoria(nombreOriginal.trim());
        return categoriaRepository.save(nueva).getIdentificador();

    }

    // TODO: Normalizar formato DD-MM-AAAA, REVISAR HORAS INTERNACIONALES
    public LocalDateTime normalizarFechaTime(LocalDateTime fecha) {
        if (fecha == null) return null;
        if (fecha.isAfter(LocalDateTime.now())) return LocalDateTime.now();
        return fecha;
    }

    public LocalDate normalizarFecha(LocalDate fecha) {
        if (fecha == null) return null;
        if (fecha.isAfter(LocalDate.now())) return LocalDate.now();
        return fecha;
    }

    // TODO: Las categorías las sube dinámicamente el administrador.

    private String quitarAcentos(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    //TODO Dependiendo de como sean las categorias subidas por el admin este metodo sirve o no
    /*
    //pone la primer letra de la palabra en mayuscula
    private String capitalizar(String s) {
        if (s == null || s.isBlank()) return s;
        String[] partes = s.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String p : partes) {
            if (p.isBlank()) continue;
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
        }
        return sb.toString().trim();
    }

     */

    public Mono<Long> normalizarUbicacion(double latitud, double longitud) {

        Mono<GeorefResponseInputDTO> monoDto = georefClient.getUbicacion(latitud, longitud);

        return monoDto.flatMap(dto -> {

            // 1. Hacemos la validación de siempre primero.
            if (dto == null || dto.getUbicacion() == null || dto.getUbicacion().getProvincia() == null || dto.getUbicacion().getMunicipio().getId() == null /* ...etc */) {

                Ciudad ciudad = obtenerCiudadDesconocida();
                return Mono.just(ciudad.getId());
            }

            return Mono.fromCallable(() -> {

                Provincia provincia = provinciaRepository.findProvinciaByNombre(dto.getUbicacion().getProvincia().getNombre());
                if (provincia == null) {
                    provincia = new Provincia(Long.parseLong(dto.getUbicacion().getProvincia().getId()), dto.getUbicacion().getProvincia().getNombre());
                    provinciaRepository.save(provincia);
                }
                // Lo mismo para la ciudad/departamento

                //Ciudad ciudad = ciudadRepository.findCiudadByNombre(dto.getUbicacion().getMunicipio().getNombre());
                Ciudad ciudad = ciudadRepository.findCiudadByNombreAndProvinciaId(
                        dto.getUbicacion().getMunicipio().getNombre(),
                        provincia.getId() // <-- Esto garantiza la unicidad
                );

                if (ciudad == null) {
                    ciudad = new Ciudad(Long.parseLong(dto.getUbicacion().getMunicipio().getId()), dto.getUbicacion().getMunicipio().getNombre(),
                            dto.getUbicacion().getLat(), dto.getUbicacion().getLon(), provincia);
                    ciudadRepository.save(ciudad);
                }

                return ciudad.getId();

            }).subscribeOn(Schedulers.boundedElastic());
        });
    }

    private Provincia obtenerProvinciaDesconocida()
    {
        Provincia provinciaDesconocida;
        provinciaDesconocida = provinciaRepository.findProvinciaByNombre("Provincia desconocida");
        if( provinciaDesconocida == null )
        {
            provinciaDesconocida = new Provincia(10000000L, "Provincia desconocida");
            provinciaRepository.save(provinciaDesconocida);
        }
        return provinciaDesconocida;
    }

    private Ciudad obtenerCiudadDesconocida()
    {
        Ciudad ciudadDesconocida;
        ciudadDesconocida = ciudadRepository.findCiudadByNombre("Provincia desconocida");
        if( ciudadDesconocida == null )
        {
            Provincia provinciaDesconocida = this.obtenerProvinciaDesconocida();
            ciudadDesconocida = new Ciudad(0L, "Provincia desconocida",0D,0D ,provinciaDesconocida);
            ciudadRepository.save(ciudadDesconocida);
        }
        return ciudadDesconocida;
    }

    public void cargarMunicipios() {
        List<MunicipioInputDTO> todos = new ArrayList<>();
        int inicio = 0;
        int max = 500;

        while (true) {
            MunicipioResponseInputDTO response = georefClient.getMunicipios(inicio, max).block();
            assert response != null;
            if (response.getMunicipios().isEmpty()) break;

            todos.addAll(response.getMunicipios());
            inicio += max;
        }


        // Persistir en tu tabla ciudad
        for (MunicipioInputDTO mun : todos) {
            System.out.println("Municipios encontrados: ");
            System.out.println(mun);

            Ciudad ciudad = new Ciudad();
            ciudad.setId(Long.parseLong(mun.getId()));
            ciudad.setNombre(mun.getNombre());
            ciudad.setLatitud(mun.getCentroide().getLat());
            ciudad.setLongitud(mun.getCentroide().getLon());

            Provincia provincia = provinciaRepository.findProvinciaByNombre(mun.getProvincia().getNombre());

            if(Objects.isNull(provincia) )
            {
                throw new ServiceException("Provincia no encontrada");
            }

            ciudad.setProvincia(provincia);

            ciudadRepository.save(ciudad);
        }
    }



}




