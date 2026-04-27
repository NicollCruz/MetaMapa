package ar.utn.ba.ddsi.clienteLiviano.exceptionHandler;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
