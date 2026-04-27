package ar.edu.utn.frba.dds.dinamica_entities.dtos.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModificacionFuenteInputDTO {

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

    private LocalDateTime fechaConfirmacion;

    private Long administradorAceptorId;

    private String sugerencia;
}
