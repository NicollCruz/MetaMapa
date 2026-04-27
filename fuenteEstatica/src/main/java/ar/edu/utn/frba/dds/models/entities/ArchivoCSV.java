package ar.edu.utn.frba.dds.models.entities;

import ar.edu.utn.frba.dds.exceptionHandler.DomainValidationException;
import ar.edu.utn.frba.dds.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.models.entities.hechos.Hecho;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "ArchivoCSV")
public class ArchivoCSV
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "nombreCSV", nullable = false)
    private String nombreCSV;

    @Column(name = "rutaCSV", nullable = false)
    private String rutaCSV;

    public ArchivoCSV(String nombreCSV, String rutaCSV) {
        if( nombreCSV.length() < 3 )
        {
            throw new DomainValidationException("El nombre del CSV no puede tener menos de 3 letras.");
        }
        this.nombreCSV = nombreCSV;

        // Queremos hacer una comprobación de ruta
        String mensajeValidacion = "¡Debe ingresar una ruta válida!";
        obtenerReader(rutaCSV, mensajeValidacion);

        ValidadorCSV.validarRuta(rutaCSV);

        this.rutaCSV = rutaCSV;
    }

    public List<Hecho> obtenerTodosLosHechos() {
        return this.lectura(this.rutaCSV, this.nombreCSV);
    }


    public List<Hecho> lectura(String ruta, String nombreCSV) {
        List<Hecho> hechosRet = new ArrayList<>();

        String mensajeDeError = "El archivo CSV ya no existe en la ruta indicada";
        try {
            Reader fileReader = obtenerReader(ruta, mensajeDeError);
            CSVReader reader = new CSVReader(fileReader);

            String[] linea;
            reader.readNext(); // saltar cabecera
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            while ((linea = reader.readNext()) != null) {
                LocalDate nuevaFecha = LocalDate.parse(linea[5], formatter);
                Categoria nuevaCategoria = new Categoria(linea[2]);
                Double linea3 = Double.parseDouble(linea[3]);
                Double linea4 = Double.parseDouble(linea[4]);

                Hecho nuevoHecho = new Hecho(linea[0], linea[1], nombreCSV, nuevaCategoria, linea3, linea4, nuevaFecha);
                hechosRet.add(nuevoHecho);
            }
            return hechosRet;
        } catch (Exception e) {
            throw new DomainValidationException("Fallo al leer el CSV. Probablemente se haya borrado o cambiado de lugar.");
        }
    }


    // NOTE: función creada por chatgpt para obtener las rutas -> Utiliza dos caminos, path absoluto y path relativo dentro de resources
    private Reader obtenerReader(String ruta, String mensajeDeError) {

        try {  // NOTE: usando path absoluto
            File file = new File(ruta);
            if (file.exists()) {
                return new FileReader(file);
            }

            // NOTE: las rutas csv deben seguir el siguiente formato, ejemplo: "archivoscsv/desastres_naturales_argentina.csv")
            InputStream is = getClass().getClassLoader().getResourceAsStream(ruta);
            if (is == null) {
                throw new DomainValidationException(mensajeDeError + ruta);
            }
            return new InputStreamReader(is);
        } catch(Exception e) {
            throw new DomainValidationException(mensajeDeError + " " + ruta);
        }
    }
}