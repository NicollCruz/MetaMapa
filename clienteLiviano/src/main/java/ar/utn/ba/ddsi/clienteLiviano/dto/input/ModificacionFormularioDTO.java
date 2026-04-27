package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import jakarta.validation.constraints.AssertTrue;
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
public class ModificacionFormularioDTO {
    private Long usuarioId; // usuario que quiere modificar su hecho

    private String nuevoTitulo;

    private String nuevaDescripcion;

    private Long nuevaCategoriaId;

    private Long viejaCategoriaId;

    private Double nuevaLatitud;

    private Double nuevaLongitud;

    private Long nuevaCiudadId;

    private String nuevoTipoMultimedia;

    private String nuevoPathMultimedia;

    private LocalDate nuevaFechaAcontecimiento;

    private Long nuevaProvinciaId;

    private Long viejaProvinciaId;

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
                nuevaFechaAcontecimiento
        ).anyMatch(Objects::nonNull);
    }

    @AssertTrue(message = "Si ingresas una latitud, debes ingresar la longitud (y viceversa)")
    public boolean isCoordenadasValidas() {
        boolean latVacia = (nuevaLatitud != null);
        boolean lonVacia = (nuevaLongitud != null);
        return latVacia == lonVacia;
    }

    @AssertTrue(message = "Si modificas la provincia, debes seleccionar una ciudad.")
    public boolean isUbicacionCompleta() {
        if (!Objects.equals(nuevaProvinciaId, viejaProvinciaId)) {
            return nuevaCiudadId != null;
        }
        return true;
    }
}
