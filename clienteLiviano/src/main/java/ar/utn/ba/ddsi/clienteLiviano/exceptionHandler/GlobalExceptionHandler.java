package ar.utn.ba.ddsi.clienteLiviano.exceptionHandler;

import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1. Not Found Error
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<?> handleNotFoundException(NotFoundException ex) {
        log.warn("Recurso no encontrado: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Recurso no encontrado", "detalle", ex.getMessage()));
    }

    // 2. ServiceException
    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<?> handleServiceException(ServiceException ex) {
        log.error("Error en lógica de negocio (Service): ", ex);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error en la capa de servicios", "detalle", ex.getMessage()));
    }

    // 3. Errores de validación
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<?> handleValidationException(ValidationException ex) {
        log.warn("Fallo de validación: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(Map.of("error", "Error de validación", "detalle", ex.getMessage()));
    }

    // 4. Capturamos errores del WebClient
    @ExceptionHandler(WebClientException.class)
    public ResponseEntity<?> manejarWebClient(WebClientException ex) { // Cambié a WebClientException (padre) para atrapar todo

        log.error("Error de comunicación con API externa: ", ex);

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        if (ex instanceof WebClientResponseException responseEx) {
            status = (HttpStatus) responseEx.getStatusCode();
        }

        return ResponseEntity.status(status)
                .body(Map.of("error", "Error en servicio externo", "detalle", ex.getMessage()));
    }

    // 5. Errores para contenido estático
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<String> manejarRecursoNoEncontrado(NoResourceFoundException ex) {
        return ResponseEntity.notFound().build();
    }

    // 6. Errores relacionados al cliente
    @ExceptionHandler({ClientAbortException.class, AsyncRequestNotUsableException.class})
    public void handleClientAbortException(Exception ex) {
        log.warn("El cliente cerró la conexión prematuramente: {}", ex.getClass().getSimpleName());
    }

    // 7. Excepción en caso que el nombre de usuario ya exista
    @ExceptionHandler(UserAlreadyExistException.class)
    public void handleUserAlreadyExist(UserAlreadyExistException ex) {
        System.out.println("El nombre de usuario ya existe.");
    }

    // 7. Excepción en caso que el nombre de usuario ya exista
    @ExceptionHandler(SpamValidationException.class)
    public void handleSpamValidation(SpamValidationException ex) {
        System.out.println("La solicitud fue rechazada por spam.");
    }

    // 8. Error 500 (Catch-All)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception ex) {
        // Este YA LO TENÍAS BIEN, por eso este sí salía en consola
        log.error("Ocurrió un error no controlado en el sistema", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Ha ocurrido un error inesperado", "codigo", ex.getMessage()));
    }
}