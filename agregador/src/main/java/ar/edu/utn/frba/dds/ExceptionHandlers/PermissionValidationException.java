package ar.edu.utn.frba.dds.ExceptionHandlers;

public class PermissionValidationException extends RuntimeException {
    public PermissionValidationException(String message) {
        super(message);
    }
}
