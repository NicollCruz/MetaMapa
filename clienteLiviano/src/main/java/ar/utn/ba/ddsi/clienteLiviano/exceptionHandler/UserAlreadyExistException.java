package ar.utn.ba.ddsi.clienteLiviano.exceptionHandler;

public class UserAlreadyExistException extends RuntimeException {
    public UserAlreadyExistException(String message) {
        super(message);
    }
}
