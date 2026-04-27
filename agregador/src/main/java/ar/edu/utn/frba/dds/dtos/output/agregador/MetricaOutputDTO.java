package ar.edu.utn.frba.dds.dtos.output.agregador;

import lombok.Data;

@Data
public class MetricaOutputDTO {
    public long cantidadDeUsuarios;
    public long cantidadDeHechos;
    public int cantidadDeHechosPendientesAprobacion;
    public long cantidadDeColecciones;
    public long cantidadDeSolicitudesDeEliminacion;
}
