package ar.edu.utn.frba.dds.dtos.input.georef;

import lombok.Data;

import java.util.List;

@Data
public class MunicipioResponseInputDTO {
    private int cantidad;
    private int inicio;
    private List<MunicipioInputDTO> municipios;
    private int total;
}
