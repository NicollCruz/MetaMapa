package ar.edu.utn.frba.dds.dinamica_entities.dtos.input;


import lombok.Data;

import java.time.LocalDate;

@Data
public class UsuarioInputDTO {
    private Long identificador; // Si el usuario no está registrado queda nulo
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private Boolean esAnonimo;

    @Data
    public static class CrearHechoInputDTO {
        private HechoInputDTO hecho;
        private UsuarioInputDTO usuario;
    }
}
