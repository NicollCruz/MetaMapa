package ar.edu.utn.frba.dds.ExceptionHandlers;

public class SpamValidationException extends RuntimeException {
    public SpamValidationException(String message) {
        super(message);
    }
}
