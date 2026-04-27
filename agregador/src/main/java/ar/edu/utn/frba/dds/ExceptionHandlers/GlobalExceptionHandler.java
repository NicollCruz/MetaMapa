package ar.edu.utn.frba.dds.ExceptionHandlers;

import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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

        response.put("mensaje", "Errores de validación");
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

    @ExceptionHandler(PermissionValidationException.class)
    public ResponseEntity<Map<String, Object>> handlePermissionValidationException(PermissionValidationException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Errores de permiso");
        response.put("errores", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(DomainValidationException.class)
    public ResponseEntity<Map<String, Object>> handleDomainValidationException(DomainValidationException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Errores de validación de dominio");
        response.put("errores", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler(SpamValidationException.class)
    public ResponseEntity<Map<String, Object>> handleSpamValidationException(DomainValidationException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("codigo", "SPAM_DETECTADO");
        response.put("mensaje", "Su solicitud no fue procesada debido a que se considera spam.");
        response.put("errores", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

}