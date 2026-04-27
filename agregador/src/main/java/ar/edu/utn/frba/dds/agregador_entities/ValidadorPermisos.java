package ar.edu.utn.frba.dds.agregador_entities;

//TODO: por el momento sigo dependiendo de entities

import ar.edu.utn.frba.dds.ExceptionHandlers.PermissionValidationException;
import ar.edu.utn.frba.dds.ExceptionHandlers.ServiceValidationException;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;
import ar.edu.utn.frba.dds.repositories.comun.IUsuarioRepositoryNEW;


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