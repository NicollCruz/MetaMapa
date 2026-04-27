package ar.edu.utn.frba.dds.usuarios_entities;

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
