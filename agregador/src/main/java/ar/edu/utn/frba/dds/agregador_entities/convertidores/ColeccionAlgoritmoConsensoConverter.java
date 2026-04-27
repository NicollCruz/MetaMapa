package ar.edu.utn.frba.dds.agregador_entities.convertidores;

import ar.edu.utn.frba.dds.ExceptionHandlers.DomainValidationException;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.*;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Objects;

@Converter(autoApply = true)
public class ColeccionAlgoritmoConsensoConverter implements AttributeConverter<IAlgoritmoDeConsenso, String> {

    @Override
    public String convertToDatabaseColumn(IAlgoritmoDeConsenso algoritmo) {
        if(Objects.isNull(algoritmo))
        {
            throw new DomainValidationException("No sé cómo hiciste para llegar acá.");
        }

        String medio = "";

        if( algoritmo instanceof ConsensoMultiplesMenciones )
        {
            medio = "MULTIPLESMENCIONES";
        }

        if( algoritmo instanceof ConsensoMayoriaSimple)
        {
            medio = "MAYORIASIMPLE";
        }

        if( algoritmo instanceof ConsensoAbsoluto)
        {
            medio = "ABSOLUTO";
        }

        if( algoritmo instanceof ConsensoPorDefecto)
        {
            medio = "PORDEFECTO";
        }

        return medio;
    }


    public IAlgoritmoDeConsenso convertToEntityAttribute(String s)
    {
        if( s == null )
        {
            throw new DomainValidationException("El algoritmo de consenso es null");
        }

        return switch (s) {
            case "MULTIPLESMENCIONES" -> new ConsensoMultiplesMenciones();
            case "MAYORIASIMPLE" -> new ConsensoMayoriaSimple();
            case "ABSOLUTO" -> new ConsensoAbsoluto();
            case "PORDEFECTO" -> new ConsensoPorDefecto();
            default -> throw new DomainValidationException("No existe el algoritmo de consenso aún");
        };
    }

}
