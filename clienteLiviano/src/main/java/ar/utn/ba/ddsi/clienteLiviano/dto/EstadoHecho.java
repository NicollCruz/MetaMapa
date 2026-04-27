package ar.utn.ba.ddsi.clienteLiviano.dto;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum EstadoHecho {
    APROBADO,
    PENDIENTE,
    MODIFICACION_PENDIENTE,
    RECHAZADO,
    SUGERENCIA;

    @JsonCreator
    public static EstadoHecho from(String value) {
        if (value == null) return null;
        return EstadoHecho.valueOf(value.toUpperCase());
    }
}
