package ar.utn.ba.ddsi.clienteLiviano.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import java.time.LocalDate;
import java.util.Objects;

@Data
public class UsuarioDTO {
    @NotBlank(message = "Debes incluir tu nombre.")
    private String nombre;
    @NotBlank(message = "Debes incluir tu apellido.")
    private String apellido;
    @NotNull(message = "Debes incluir tu fecha de nacimiento.")
    @PastOrPresent(message = "La fecha no puede ser futura.")
    private LocalDate fechaNacimiento;
    @NotBlank(message = "Debes incluir tu nombre de usuario.")
    private String usuario;
    @NotBlank(message = "Debes incluir tu contraseña.")
    private String contrasenia;
    @NotBlank(message = "Debes repetir tu contraseña.")
    private String repetirContrasenia;

}
