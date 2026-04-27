package ar.edu.utn.frba.dds.models.entities.criterios;

import ar.edu.utn.frba.dds.models.dtos.output.CriterioOutputDTO;
import ar.edu.utn.frba.dds.models.entities.hechos.Categoria;

import java.time.LocalDate;

public class ConversorDeCriterio {

    public static Criterio construir(CriterioOutputDTO dto) {
        String tipo = dto.getTipo().toLowerCase();

        return switch (tipo) {
            case "categoria" -> new CriterioCategoria(new Categoria(dto.getValor()));
            case "descripcion" -> new CriterioDescripcion(dto.getValor());
            case "titulo" -> new CriterioTitulo(dto.getValor());
            case "fecha" -> new CriterioFecha(
                    LocalDate.parse(dto.getValor()),
                    LocalDate.parse(dto.getValorSecundario())
            );
            case "fechacarga" -> new CriterioFechaCarga(
                    LocalDate.parse(dto.getValor()),
                    LocalDate.parse(dto.getValorSecundario())
            );
            case "ubicacion" -> new CriterioUbicacion(
                    Double.parseDouble(dto.getValor()),
                    Double.parseDouble(dto.getValorSecundario())
            );
            default -> throw new IllegalArgumentException("Tipo de criterio no reconocido: " + dto.getTipo());
        };

    }

}
