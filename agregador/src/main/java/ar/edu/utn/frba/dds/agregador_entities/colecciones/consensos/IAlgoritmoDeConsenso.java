package ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public interface IAlgoritmoDeConsenso {
    TipoDeConsenso tipoDeConsenso();

    List<Hecho> consensuar (List<Hecho> hechos);

    //Metodo clave de hecho con metodos helpers

    default String claveCanonica(Hecho h) {
        String titulo = normalizar(h.getTitulo());
        String desc   = normalizar(h.getDescripcion());
        String catId  = String.valueOf(h.getCategoriaId());
        String lat    = redondear(h.getLatitud());
        String lon    = redondear(h.getLongitud());
        String fecha  = safeDate(h.getFechaAcontecimiento());
        return titulo + "|" + desc + "|" + catId + "|" + lat + "|" + lon + "|" + fecha;
    }

    default String normalizar(String s) {
        if (s == null) return "";
        String lower = s.trim().toLowerCase();
        String sinAcentos = Normalizer.normalize(lower, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.replaceAll("\\s+", " ");
    }

    default String redondear(Double v) {
        if (v == null) return "null";
        return String.format(Locale.US, "%.5f", v);
    }

    default String safeDate(LocalDate d) {
        return d == null ? "null" : d.toString();
    }

}
