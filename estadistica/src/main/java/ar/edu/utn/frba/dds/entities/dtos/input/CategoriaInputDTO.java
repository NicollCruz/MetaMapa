package ar.edu.utn.frba.dds.entities.dtos.input;

import lombok.Data;

import java.util.List;

@Data
public class CategoriaInputDTO {
    String Nombre;
    List<HechoInputDTO> hechos;
}
