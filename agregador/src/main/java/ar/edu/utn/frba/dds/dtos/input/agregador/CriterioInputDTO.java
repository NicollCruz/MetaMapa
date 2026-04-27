package ar.edu.utn.frba.dds.dtos.input.agregador;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CriterioInputDTO
{
    /*
    @NotBlank(message = "¡Debe incluir el tipo de criterio!")
    private String tipo;
    @NotBlank(message = "¡Debe incluir al menos un valor!")
    private String valor;
    private String valorSecundario; // para fechas u otras combinaciones


    public CriterioInputDTO(String tipo, String valor, String valorSecundario)
    {
        this.tipo = tipo;
        this.valor = valor;
        this.valorSecundario = valorSecundario;
    }
*/
    @NotBlank
    private String tipo;

    private String valor;
    private String valorSecundario;
}