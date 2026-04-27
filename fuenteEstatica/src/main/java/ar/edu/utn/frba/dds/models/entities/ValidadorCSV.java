package ar.edu.utn.frba.dds.models.entities;

import com.opencsv.CSVReader;
import ar.edu.utn.frba.dds.exceptionHandler.DomainValidationException;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

public class ValidadorCSV {

    private static final String[] ENCABEZADOS_ESPERADOS = {
            "Título", "Descripción", "Categoría", "Latitud", "Longitud", "Fecha del hecho"
    };

    public static void validarRuta(String ruta) {
        try {
            InputStream is = obtenerInputStream(ruta);
            validarStream(is);
        } catch (DomainValidationException e) {
            throw new DomainValidationException("Error al abrir o cerrar el archivo: " + e.getMessage());
        }
    }

    private static InputStream obtenerInputStream(String ruta) {
        try {
            File file = new File(ruta);
            if (file.exists() && file.isFile()) {
                return new FileInputStream(file);
            }
            InputStream is = ValidadorCSV.class.getClassLoader().getResourceAsStream(ruta);
            if (is != null) {
                return is;
            }
            throw new DomainValidationException("No se encontró el archivo en la ruta especificada: " + ruta);
        } catch (FileNotFoundException e) {
            throw new DomainValidationException("No se pudo acceder al archivo: " + ruta);
        }
    }

    private static void validarStream(InputStream inputStream) {
        try {
            Reader reader = new InputStreamReader(inputStream);
            CSVReader csvReader = new CSVReader(reader);

            String[] encabezados = csvReader.readNext();
            if (encabezados == null) {
                throw new DomainValidationException("El archivo CSV está vacío.");
            }

            if (!Arrays.equals(encabezados, ENCABEZADOS_ESPERADOS)) {
                throw new DomainValidationException(
                        "Encabezados inválidos. Se esperaba: " + Arrays.toString(ENCABEZADOS_ESPERADOS) +
                                " pero se recibió: " + Arrays.toString(encabezados)
                );
            }

            String[] linea;
            int numeroFila = 1;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            while ((linea = csvReader.readNext()) != null) {
                numeroFila++;

                if (linea.length != 6) {
                    throw new DomainValidationException("Error en fila " + numeroFila + ": La línea no tiene 6 columnas.");
                }

                try {
                    if(linea[0].trim().isEmpty()) throw new Exception("Título vacío");
                    if(linea[2].trim().isEmpty()) throw new Exception("Categoría vacía");

                    try { Double.parseDouble(linea[3]); } catch (NumberFormatException e) { throw new Exception("Latitud inválida"); }
                    try { Double.parseDouble(linea[4]); } catch (NumberFormatException e) { throw new Exception("Longitud inválida"); }

                    try { LocalDate.parse(linea[5], formatter); } catch (DateTimeParseException e) { throw new Exception("Formato de fecha inválido (se espera dd/MM/yyyy)"); }

                } catch (Exception e) {
                    throw new DomainValidationException("Error en fila " + numeroFila + ": " + e.getMessage());
                }
            }
        } catch (DomainValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new DomainValidationException("Error inesperado leyendo el CSV: " + e.getMessage());
        }
    }
}