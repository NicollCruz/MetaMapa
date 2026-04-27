package ar.edu.utn.frba.dds.agregador_entities.colecciones;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

//import ar.edu.utn.frba.dds.agregador_entities.consensos.AlgoritmoDeConsenso;
import ar.edu.utn.frba.dds.ExceptionHandlers.DomainValidationException;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.IAlgoritmoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.convertidores.ColeccionAlgoritmoConsensoConverter;
import ar.edu.utn.frba.dds.agregador_entities.criterios.Criterio;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Fuente;
import ar.edu.utn.frba.dds.agregador_entities.hechos.FuenteData;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "coleccion")
@Data
public class Coleccion {
    // Datos inherentes de la colección.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    // NOTE: EAGER PARA TRAERNOS LOS DATOS DE LA BASE DE DATOS AL OBTENER LA COLECCION
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "coleccion_hecho_asociados",
            joinColumns = @JoinColumn(name = "coleccionId"),
            inverseJoinColumns = @JoinColumn(name = "hechoId")
    )
    private List<Hecho> hechosAsociados;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "coleccion_hecho_consensuado",
            joinColumns = @JoinColumn (name = "coleccionId"),
            inverseJoinColumns = @JoinColumn (name = "hechoId")
    )
    private List<Hecho> hechosConsensuados;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "coleccionId")
    private List<Criterio> criterios;

    // Datos administrativos.
    @Column(name = "estaOculto", nullable = false)
    private Boolean estaOculto;

    @Column(name = "handle", nullable = false, unique = true)
    private String handle;

    @Column(name = "idAdministrador")
    private Long administradorCreador;

    @Convert(converter = ColeccionAlgoritmoConsensoConverter.class)
    @Column(name = "algoritmoDeConsenso")
    private IAlgoritmoDeConsenso algoritmoDeConsenso;

    @Enumerated(EnumType.STRING)
    private Fuente fuenteOrigen;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "coleccion_fuente_asociadas",
            joinColumns = @JoinColumn(name = "coleccionId"),
            inverseJoinColumns = @JoinColumn(name = "fuenteDataId")
    )
    private List<FuenteData> fuentesAsociadas;

    public Coleccion(String titulo, String descripcion,
                     Long administradorCreador, IAlgoritmoDeConsenso algoritmoDeConsenso) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechosAsociados = new ArrayList<>();
        this.hechosConsensuados = new ArrayList<>();
        this.criterios = new ArrayList<>();
        this.fuentesAsociadas = new ArrayList<>();
        this.administradorCreador = administradorCreador;
        estaOculto = false;
        this.algoritmoDeConsenso = algoritmoDeConsenso;
        this.handle = UUID.randomUUID().toString();
    }

    public void agregarFuenteAsociada(FuenteData fuenteData) {
        this.fuentesAsociadas.add(fuenteData);
    }

    public void eliminarFuenteAsociada(FuenteData fuenteData) {
        this.fuentesAsociadas.remove(fuenteData);
    }

    public void agregarFuentes(List<FuenteData> listaFuentes) {
        vaciarFuentes();
        this.setFuentesAsociadas(listaFuentes);
    }

    public void agregarCriterio(Criterio criterio)
    {
        this.criterios.add(criterio);
    }

    public void eliminarCriterio(Long idCriterio)
    {
        Criterio criterio = criterios.stream().filter(c -> Objects.equals(c.getId(), idCriterio)).findFirst().orElse(null);
        if( criterio == null )
        {
            throw new DomainValidationException("Este criterio no existe.");
        }
        this.criterios.remove(criterio);
    }

    public void agregarVariosCriterios(List<Criterio> criterios)
    {
        this.criterios.addAll(criterios);
    }

    public void agregarAlgoritmoConsenso(IAlgoritmoDeConsenso algoritmoConsenso)
    {
        this.algoritmoDeConsenso = algoritmoConsenso;
    }

    public void actualizarColeccion(String nuevoTitulo, String nuevaDescripcion)
    {
        this.titulo = nuevoTitulo;
        this.descripcion = nuevaDescripcion;
    }

    public void ocultar() {
        this.estaOculto = true;
    }

    public List<Hecho> obtenerHechosPorCriterio(List<Criterio> criterios) {
        if (criterios == null || criterios.isEmpty()) {
            return hechosAsociados;
        }
        return hechosAsociados.stream()
                .filter(hecho -> criterios.stream().allMatch(criterio -> criterio.aplicarCriterio(hecho)))
                .collect(Collectors.toList());
    }

    public List<Hecho> obtenerHechosAsociados()
    {
        return hechosAsociados.stream().filter(h -> !(h.getOculto())).collect(Collectors.toList());
    }

    public List<Hecho> obtenerHechosConsensuados()
    {
        this.consensuarHechos();
        return hechosConsensuados;
    }

    // Para subir un hecho a la colección
    public void cargarHecho(Hecho hecho)
    {
        if( !(hechoRepetido(hecho))  && ( criterios.isEmpty() || cumpleCriterio(hecho) ) )
        {
            agregarHecho(hecho);
        }
    }

    public void limpiarCriterios(){
        this.criterios.clear();
    }


    public void setearFuente(Fuente nuevaFuente)
    {
        this.fuenteOrigen = nuevaFuente;
    }

    public void vaciarFuentes() {
        this.fuentesAsociadas.clear();
    }

    public void setearListaAsociados(List<Hecho> nuevosHechos) {
        if (nuevosHechos == null) {
            this.hechosAsociados = new ArrayList<>();
        } else {
            this.hechosAsociados = new ArrayList<>(nuevosHechos);
        }
    }


    public void setearListaConsensuados(List<Hecho> nuevosHechos) {
        if (nuevosHechos == null) {
            this.hechosConsensuados = new ArrayList<>();
        } else {
            this.hechosConsensuados = new ArrayList<>(nuevosHechos);
        }
    }
    // ------ Métodos de uso propio de la colección ------
    private void agregarHecho(Hecho hecho)
    {
        hechosAsociados.add(hecho);
    }

    private Boolean cumpleCriterio(Hecho hecho)
    {
        return criterios.stream().allMatch(c -> c.aplicarCriterio(hecho));
    }

    // Sirve para consensuar los hechos
    private void consensuarHechos()
    {
        this.hechosConsensuados = algoritmoDeConsenso.consensuar(hechosAsociados);
    }

    // TODO: Cambié acá -- LUCAS --
    private Boolean hechoRepetido(Hecho nuevoHecho){
        return this.hechosAsociados.stream().anyMatch(existente -> existente.esIgualPorAtributosClave(existente, nuevoHecho)
                && existente.mismaFuente(existente, nuevoHecho));
    }
}