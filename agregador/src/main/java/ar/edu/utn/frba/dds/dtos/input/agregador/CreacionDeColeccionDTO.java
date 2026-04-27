package ar.edu.utn.frba.dds.dtos.input.agregador;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CreacionDeColeccionDTO {
    @NotNull(message = "El id del administrador es obligatorio.")
    private Long idAdmin;
    @NotBlank(message = "El titulo es obligatorio.")
    private String titulo;
    @NotBlank(message = "La descripcion es obligatoria.")
    private String descripcion;

    // Atributos no obligatorios
    private List<CriterioInputDTO> criterios = new ArrayList<>();

    @NotNull
    private List<FuenteInputDTO> fuentes = new ArrayList<>();

    //@NotBlank(message = "La fuente asociada es obligatoria")
    private String fuenteNueva;

    private String algoritmoDeConsenso;
}

