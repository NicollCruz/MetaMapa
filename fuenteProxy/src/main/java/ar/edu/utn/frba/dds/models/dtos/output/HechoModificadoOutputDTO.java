package ar.edu.utn.frba.dds.models.dtos.output;

import ar.edu.utn.frba.dds.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.models.entities.hechos.ContenidoMultimedia;
import lombok.Data;

import java.time.LocalDate;

@Data
public class HechoModificadoOutputDTO {
    private Long identificador;

    private Long numeroDeCambio; // Sirve para ver el numero de cambio del hecho, por ejemplo, de ser 4, quiere decir que es el 4to cambio realizado

    private String nuevoTitulo;

    private String nuevaDescripcion;

    private Long nuevaCategoriaId;

    private Double nuevaLatitud;

    private Double nuevaLongitud;

    private Long nuevaCiudadId;

    private LocalDate nuevaFechaAcontecimiento;

    private String nuevoTipoMultimedia;

    private String nuevaMultimediaPath;

    // Información administrativa
    private String estado;

    private LocalDate fechaConfirmacion;

    private Long administradorAceptorId;

    private String sugerencia;
}
