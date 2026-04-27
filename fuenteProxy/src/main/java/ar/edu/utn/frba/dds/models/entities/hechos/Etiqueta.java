package ar.edu.utn.frba.dds.models.entities.hechos;

import lombok.Getter;

@Getter
public class Etiqueta
{
    private String nombreEtiqueta;

    public Etiqueta(String nuevoNombreEtiqueta)
    {
        this.nombreEtiqueta = nuevoNombreEtiqueta;
    }
}
