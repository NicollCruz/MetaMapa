package ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos;

import ar.edu.utn.frba.dds.agregador_entities.colecciones.Coleccion;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "resultadoDeConsenso")
@Entity
public class ResultadoDeConsenso {

    @Id @GeneratedValue
    private Long identificador;

    // NOTE: Antes JoinTable, debe ser JoinColumn
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hechoId")
    private Hecho hecho;


    @Enumerated(EnumType.STRING)
    @Column(name = "tipoDeConsenso",nullable = false)
    private  TipoDeConsenso tipoDeConsenso;

    @Column(name = "fechaDeEvaluacion")
    private LocalDateTime fechaEvaluacion;

}
