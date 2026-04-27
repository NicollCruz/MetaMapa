package ar.edu.utn.frba.dds.dinamica_entities.dtos.input;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Objects;
import java.util.stream.Stream;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModificacionInputDTO {
    @NotNull(message = "Debe incluir la id del usuario.")
    private Long usuarioId; // usuario que quiere modificar su hecho

    private String nuevoTitulo;

    private String nuevaDescripcion;

    private Long nuevaCategoriaId;

    private Double nuevaLatitud;

    private Double nuevaLongitud;

    private Long nuevaCiudadId;

    private String nuevoTipoMultimedia;

    private String nuevoPathMultimedia;

    private LocalDate nuevaFechaAcontecimiento;

    @AssertTrue(message = "Debe modificar al menos un campo")
    public boolean isAlMenosUnCampoModificado() {
        return Stream.of(
                nuevoTitulo,
                nuevaDescripcion,
                nuevaCategoriaId,
                nuevaLatitud,
                nuevaLongitud,
                nuevaCiudadId,
                nuevaFechaAcontecimiento,
                nuevoTipoMultimedia,
                nuevoPathMultimedia,
                nuevaFechaAcontecimiento
        ).anyMatch(Objects::nonNull);
    }
}
