package ar.edu.utn.frba.dds.dinamica_entities;

//TODO: por el momento sigo dependiendo de entities
// FIXME: ver cómo cambia a futuro.
import ar.edu.utn.frba.dds.exceptionHandler.PermissionValidationException;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;
import jakarta.validation.ValidationException;


// Decidí crear una clase que agrupe los comportamientos de validar permiso
public class ValidadorPermisos
{
    public void validarPermisoSoloAdmin(Usuario administrador)
    {
        if( !administrador.esAdministrador())
        {
            throw new PermissionValidationException("No tienes permisos para realizar esta accion.");
        }
    }

    public void validarPermisoSoloContribuyente(Usuario contribuyente)
    {
        if( !contribuyente.esContribuyente() )
        {
            throw new PermissionValidationException("No tienes permisos para realizar esta accion.");
        }
    }
}