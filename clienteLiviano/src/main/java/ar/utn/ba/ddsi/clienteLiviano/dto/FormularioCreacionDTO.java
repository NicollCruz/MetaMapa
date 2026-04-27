package ar.utn.ba.ddsi.clienteLiviano.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
public class FormularioCreacionDTO {
    @NotBlank(message = "El título no puede estar vacío.")
    private String titulo;
    @NotBlank(message = "La descripción no puede estar vacía.")
    private String descripcion;
    @NotNull(message = "Debe incluir una categoría")
    private Long categoriaId;

    private Long provinciaId;
    @NotNull(message = "Debe seleccionar una ciudad.")
    private Long ciudadId;

    private Double latitud;
    private Double longitud;
    @NotNull(message = "Debe incluir la fecha del acontecimiento.")
    @PastOrPresent(message = "La fecha no puede ser futura.")
    private LocalDate fechaAcontecimiento;
    private String tipo_multimedia;
    private String contenido_multimedia;
    private MultipartFile archivo;
    private Long idUsuario;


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
