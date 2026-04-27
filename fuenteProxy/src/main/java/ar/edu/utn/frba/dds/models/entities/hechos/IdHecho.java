package ar.edu.utn.frba.dds.models.entities.hechos;
import java.util.concurrent.atomic.AtomicLong;

public class IdHecho
{
    private static final AtomicLong idGenerator = new AtomicLong(1);

    public static Long obtenerNuevaId()
    {
        return idGenerator.getAndIncrement();
    }
}