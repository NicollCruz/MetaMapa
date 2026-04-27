package ar.edu.utn.frba.dds.entities.dtos.input;

import lombok.Data;

import java.time.LocalDate;

@Data
    public class HechoInputDTO {
        private String titulo;
        private String descripcion;
        private String categoria;
        private Double latitud;
        private Double longitud;
        private LocalDate fechaAcontecimiento;
        private String contenidoMultimedia; // A CONTEMPLAR A FUTURO

        public HechoInputDTO(String titulo, String descripcion, String categoria, Double latitud, Double longitud, LocalDate fechaAcontecimiento, String contenidoMultimedia) {
            this.titulo = titulo;
            this.descripcion = descripcion;
            this.categoria = categoria;
            this.latitud = latitud;
            this.longitud = longitud;
            this.fechaAcontecimiento = fechaAcontecimiento;
            this.contenidoMultimedia = contenidoMultimedia;
        }

    }
