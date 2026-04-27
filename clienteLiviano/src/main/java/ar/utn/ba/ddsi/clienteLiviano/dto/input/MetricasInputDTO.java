package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.Data;

@Data
public class MetricasInputDTO {
    public long cantidadDeUsuarios;
    public long cantidadDeHechos;
    public int cantidadDeHechosPendientesAprobacion;
    public long cantidadDeColecciones;
    public long cantidadDeSolicitudesDeEliminacion;
}
