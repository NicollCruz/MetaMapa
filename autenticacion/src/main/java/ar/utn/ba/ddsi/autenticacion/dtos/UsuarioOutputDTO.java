package ar.utn.ba.ddsi.autenticacion.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UsuarioOutputDTO {
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
}