package ar.edu.utn.frba.dds.exceptionHandler;

// lo usaremos para las excepciones de nuestra aplicación -> Por el momento solo implementado en UsuarioService
public class ServiceValidationException extends RuntimeException{
    public ServiceValidationException(String message) {
        super(message);
    }
}
