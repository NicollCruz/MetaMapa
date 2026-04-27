package ar.utn.ba.ddsi.clienteLiviano.exceptionHandler;

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
