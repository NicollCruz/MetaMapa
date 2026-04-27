package ar.edu.utn.frba.dds.models.dtos.input;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UsuarioInputDTO {
    private Long identificador; // Si el usuario no está registrado queda nulo
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private Boolean esAnonimo;
}
