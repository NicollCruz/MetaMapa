package ar.edu.utn.frba.dds.dtos.output.agregador;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ColeccionDataInputDTO {
    private String handle;
    private String titulo;
    private String descripcion;
    private String nombreCreador;
    private Integer cantidadHechos;
}
