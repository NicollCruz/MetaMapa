package ar.utn.ba.ddsi.clienteLiviano.exceptionHandler;

public class SpamValidationException extends RuntimeException {
    public SpamValidationException(String message) {
        super(message);
    }
}
