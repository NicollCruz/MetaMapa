package ar.edu.utn.frba.dds.dtos.input.agregador;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CriterioEliminacionDTO {
    @NotNull(message = "Debe incluir el id del administrador.")
    Long idUsuario;
    @NotNull(message = "Debe incluir el id del criterio")
    Long idCriterio;
}
