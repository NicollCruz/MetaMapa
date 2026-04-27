package ar.edu.utn.frba.dds.models.dtos.input;


import lombok.Data;

import java.util.List;

@Data
public class ColeccionMetaMapaResponseDTO {
    private List<ColeccionMetaMapaInputDTO> colecciones;
}