package ar.edu.utn.frba.dds.agregador_entities.criterios;


import ar.edu.utn.frba.dds.ExceptionHandlers.DomainValidationException;
import ar.edu.utn.frba.dds.ExceptionHandlers.ServiceValidationException;
import ar.edu.utn.frba.dds.dtos.input.agregador.CriterioInputDTO;

import java.time.LocalDate;

public class ConversorDeCriterio {

    /*
    public static Criterio construir(CriterioInputDTO dto) {
        if (dto.getTipo() == null) {
            throw new DomainValidationException("El tipo de la categoría no puede ser nulo.");
        }
        if (dto.getValor() == null) {
            throw new DomainValidationException("El valor de la categoría no puede ser nulo.");
        }

        String tipo = dto.getTipo().toLowerCase();
        return switch (tipo) {
            case "categoria" -> new CriterioCategoria(Long.parseLong(dto.getValor())); //TODO: si no ingresas un numero
            case "descripcion" -> new CriterioDescripcion(dto.getValor());
            case "titulo" -> new CriterioTitulo(dto.getValor());
            case "fecha" -> new CriterioFecha( //TODO: ver como normalizar yyyy-mm-dd, tal vez un utc
                    LocalDate.parse(dto.getValor()),
                    LocalDate.parse(dto.getValorSecundario())
            );
            case "fechacarga" -> new CriterioFechaCarga(
                    LocalDate.parse(dto.getValor()),
                    LocalDate.parse(dto.getValorSecundario())
            );
            case "ubicacion" -> new CriterioUbicacion(
                    dto.getValor(),
                    dto.getValorSecundario()
            );
            default -> throw new ServiceValidationException("Tipo de criterio no reconocido: " + dto.getTipo());
        };

     */

    public static Criterio construir(CriterioInputDTO dto) {
        if (dto.getTipo() == null) {
            throw new DomainValidationException("El tipo no puede ser nulo.");
        }
        System.out.println("LLeguee aca 09 **construir** en conversor de criterios");

        String tipo = dto.getTipo().toLowerCase();
        return switch (tipo) {
            case "criteriocategoria","categoria" -> {
                try {
                    yield new CriterioCategoria(Long.parseLong(dto.getValor()));
                } catch (NumberFormatException e) {
                    throw new DomainValidationException("El valor de categoría debe ser numérico.");
                }
            }
            case "criteriodescripcion","descripcion" -> new CriterioDescripcion(dto.getValor());

            case "criteriotitulo","titulo" -> new CriterioTitulo(dto.getValor());

            case "criteriofecha","fecha" -> {
                LocalDate desde = LocalDate.parse(dto.getValor());
                LocalDate hasta = dto.getValorSecundario() != null
                        ? LocalDate.parse(dto.getValorSecundario())
                        : null;
                yield new CriterioFecha(desde, hasta);
            }
            case "criteriofechacarga","fechacarga" -> {
                LocalDate desde = LocalDate.parse(dto.getValor());
                LocalDate hasta = dto.getValorSecundario() != null
                        ? LocalDate.parse(dto.getValorSecundario())
                        : null;
                yield new CriterioFechaCarga(desde, hasta);
            }
            case "criterioubicacion","ubicacion" -> new CriterioUbicacion(dto.getValor(),
                    dto.getValorSecundario() != null ? dto.getValorSecundario() : "");
            default -> throw new ServiceValidationException("Tipo de criterio no reconocido: " + dto.getTipo());
        };
    }

}