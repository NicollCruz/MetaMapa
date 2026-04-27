package ar.utn.ba.ddsi.clienteLiviano.exceptionHandler;

public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }
}
