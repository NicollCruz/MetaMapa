package ar.edu.utn.frba.dds.ExceptionHandlers;

public class DomainValidationException extends RuntimeException{
    public DomainValidationException(String mensaje){
        super(mensaje);
    }
}
