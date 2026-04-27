package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dtos.input.agregador.CategoriaInputDTO;
import ar.edu.utn.frba.dds.dtos.output.agregador.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IAgregadorService {

    List<CategoriaOutputDTO> listarCategorias();

    public Page<HechoOutputDTO> retornarHechos(Long idOrigen, String fuenteOrigen, Pageable pageable);

    HechoOutputDTO obtenerHechoPorId(Long id);

    CategoriaOutputDTO crearCategoria(CategoriaInputDTO categoriaNueva);

    Page<HechoOutputDTO> obtenerHechosPorUsuario (Long idUsuario, Pageable pageable);

    List<HechoOutputDTO> retornarHechosPorUsuario(Long IdUsuario);

    List<ColeccionOutputDTO> retornarColeccionesDestacadas();

    List<HechoOutputDTO> retornarHechosDestacados();

    MetricaOutputDTO retornarMetricas();

    int obtenerCantidadHechosPendientes();

    List<ProvinciaOutputDTO> obtenerProvincias();

    List<CiudadOutputDTO> obtenerCiudades(Long id);

    String obtenerCategoriaConMasHechos();

    Long obtenerCantidadDeApariciones();

    String diaConMasHechos(Long categoriaId);

    Long cantidadHechosEnEseDia(Long categoriaId);

    Long cantidadDeSolicitudesSpam();

    List<NombreCriterioOutputDTO> obtenerCriterios();

    List<FuenteOutputDTO> obtenerFuentes();
}
