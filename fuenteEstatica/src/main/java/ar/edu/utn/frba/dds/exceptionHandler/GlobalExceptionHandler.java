package ar.edu.utn.frba.dds.exceptionHandler;

import com.opencsv.exceptions.CsvValidationException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> response = new HashMap<>();
        String errores = ex.getBindingResult().getAllErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining(", "));

        response.put("mensaje", "Datos ingresados incorrectamente.");
        response.put("errores", errores);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ServiceValidationException.class)
    public ResponseEntity<Map<String, Object>> handleServiceValidationException(ServiceValidationException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Errores de validación");
        response.put("errores", ex.getMessage());
        if( ex.getMessage().contains("no existe")){
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DomainValidationException.class)
    public ResponseEntity<Map<String, Object>> handleDomainValidationException(DomainValidationException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Errores de validación de dominio");
        response.put("errores", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler(PermissionValidationException.class)
    public ResponseEntity<Map<String, Object>> handlePermissionValidationException(PermissionValidationException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Errores de permiso");
        response.put("errores", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.METHOD_NOT_ALLOWED);
    }

}
