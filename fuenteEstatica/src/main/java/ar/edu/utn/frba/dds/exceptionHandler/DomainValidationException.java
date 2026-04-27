package ar.edu.utn.frba.dds.exceptionHandler;

public class DomainValidationException extends RuntimeException{
    public DomainValidationException(String mensaje){
        super(mensaje);
    }
}
