package ar.edu.utn.frba.dds.models.dtos.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ArchivoCSVInputDTO {
    @NotBlank(message = "¡Debe introducir el nombre de su CSV!")
    private String nombreCSV;
    @NotBlank(message = "¡Debe introducir la ruta de un CSV!")
    private String rutaCSV;
}
