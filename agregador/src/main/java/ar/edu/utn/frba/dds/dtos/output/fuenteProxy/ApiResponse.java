package ar.edu.utn.frba.dds.dtos.output.fuenteProxy;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApiResponse<T>{
    private boolean success;
    private String mensaje;
    private T data;
    private int statusCode;
    private LocalDateTime timestamp;

    public ApiResponse(boolean success, String mensaje, T data, int statusCode) {
        this.success = success;
        this.mensaje = mensaje;
        this.data = data;
        this.statusCode = statusCode;
        this.timestamp = LocalDateTime.now();
    }


}
