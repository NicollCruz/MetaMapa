package ar.edu.utn.frba.dds.dtos.input.agregador;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Data
public class ActualizarColeccionInputDTO {

    private String titulo;

    private String descripcion;

    private String fuenteNueva;

    @NotNull(message = "¡Debe incluir el id del administrador!")
    private Long idAdmin;

    private List<CriterioInputDTO> criterios;

    private List<FuenteInputDTO> fuentes;

    private String algoritmoDeConsenso;

    /*
    @AssertTrue(message = "Debe proporcionar al menos un campo para actualizar (tituloColeccion o descripcionColeccion).")
    @JsonIgnore
    private boolean isAlMenosUnCampoParaActualizarPresente() {
        return tituloColeccion != null || descripcionColeccion != null || nuevaFuente != null;
    }
    */
}
