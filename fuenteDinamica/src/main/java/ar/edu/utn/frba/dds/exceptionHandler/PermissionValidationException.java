package ar.edu.utn.frba.dds.exceptionHandler;

public class PermissionValidationException extends RuntimeException {
    public PermissionValidationException(String message) {
        super(message);
    }
}
