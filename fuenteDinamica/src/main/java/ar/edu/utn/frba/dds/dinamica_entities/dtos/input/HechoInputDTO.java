package ar.edu.utn.frba.dds.dinamica_entities.dtos.input;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class HechoInputDTO {
    @NotBlank(message = "Debe ingresar un titulo.")
    private String titulo;

    @NotBlank(message = "Debe ingresar una descripcion.")
    private String descripcion;

    @NotNull(message = "Debe seleccionar una categoría.")
    @Positive(message = "La categoría debe ser un número positivo.")
    private Long categoriaId;

    private Double latitud;
    private Double longitud;

    @NotNull(message = "Debe seleccionar una ciudad.")
    @Positive(message = "La ciudad debe ser un número positivo.")
    private Long ciudadId;

    @PastOrPresent(message = "La fecha no puede ser futura.")
    private LocalDate fechaAcontecimiento;

    private String tipoMultimedia;
    private String pathMultimedia;

    private Long usuarioId;

    @AssertTrue(message = "Si ingresas una latitud, debes ingresar la longitud (y viceversa)")
    public boolean isCoordenadasValidas() {
        boolean latVacia = (latitud != null);
        boolean lonVacia = (longitud != null);

        // Lógica XOR inversa (XNOR):
        // O ambas están vacías (true == true) -> OK
        // O ambas están llenas (false == false) -> OK
        // Si una está llena y la otra vacía -> ERROR
        return latVacia == lonVacia;
    }
}