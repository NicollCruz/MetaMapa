package ar.edu.utn.frba.dds.dtos.output.agregador;

import lombok.Data;

@Data
public class CriterioOutputDTO
{
    private String tipo;
    private String valor;
    private String valorSecundario; // para fechas u otras combinaciones

    public CriterioOutputDTO(String tipo, String valor, String valorSecundario)
    {
        this.tipo = tipo;
        this.valor = valor;
        this.valorSecundario = valorSecundario;
    }

}