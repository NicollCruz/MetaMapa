package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import ar.utn.ba.ddsi.clienteLiviano.dto.output.CriterioOutputDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ColeccionInputDTO {
    private Long idAdmin;

    @NotBlank (message = "El titulo no puede estar vacio")
    @Size (max = 100, message = "El titulo no puede superar 100 caracteres")
    private String titulo;

    @NotBlank (message = "La descripcion no puede estar vacio")
    @Size (max = 500, message = "La descripcion no puede superar 500 caracteres")
    private String descripcion;

    // Al seleccionar, tenemos ids, luego armaremos el DTO en sí
    private List<Long> idsFuentesAsociadas;

    private List<FuenteInputDTO> fuentes = new ArrayList<>();

    private String fuenteNueva;

    private String algoritmoDeConsenso;

    private List<CriterioInputValoresDTO> criterios;

}
