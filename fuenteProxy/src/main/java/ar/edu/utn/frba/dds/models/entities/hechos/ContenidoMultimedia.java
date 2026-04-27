package ar.edu.utn.frba.dds.models.entities.hechos;

import lombok.Data;

@Data
public class ContenidoMultimedia
{
    //TODO: ver bien cómo implementarlo a futuro
    private String tipo;
    private String contenido; // por el momento se guarda la ruta al contenido multimedia
}
