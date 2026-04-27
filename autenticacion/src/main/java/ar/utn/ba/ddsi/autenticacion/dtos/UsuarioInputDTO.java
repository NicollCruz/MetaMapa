package ar.utn.ba.ddsi.autenticacion.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UsuarioInputDTO {
    @NotBlank(message = "El nombre no puede estar vacío.")
    private String nombre;

    @NotBlank(message = "El apellido no puede estar vacío.")
    private String apellido;

    @NotNull(message = "La fecha de nacimiento es obligatoria.")
    @JsonFormat(pattern = "yyyy-MM-dd") // Formato esperado para la fecha
    private LocalDate fechaNacimiento;

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    private String usuario;

    @NotBlank(message = "La contraseña es requerida.")
    private String contrasenia;

    /* //NOTE: De momento asumiremos que los usuarios registrados no buscan ser anónimos.
    @NotNull(message = "Debe definir si quiere ser anónimo.")
    private Boolean esAnonimo;
     */

    /*
    @NotBlank(message = "Debe tener definido su rol.") // NOTE: Todos los registros desde el front serán contribuyente.
    private String rol;
     */

    /* // NOTE: el modo de navegación será gestionado exclusivamente en el frontend.
    @NotBlank(message = "Debe definir su modo de navegación") // En principio, no tenemos un modo de navegación default.
    private String modoNavegacion;
     */
}
