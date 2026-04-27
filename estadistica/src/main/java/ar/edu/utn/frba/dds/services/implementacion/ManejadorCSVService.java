package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.entities.dtos.output.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.services.IManejadorCSVService;
import com.opencsv.CSVWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ManejadorCSVService implements IManejadorCSVService {
        @Override
        public byte[] exportarColeccionesACsv(List<ColeccionOutputDTO> colecciones) {
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                 OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
                 CSVWriter csvWriter = new CSVWriter(writer)) {

                outputStream.write(0xEF);
                outputStream.write(0xBB);
                outputStream.write(0xBF);

                csvWriter.writeNext(new String[]{
                        "Nombre Colección",
                        "Provincia con Más Hechos",
                        "Horario con Más Hechos"
                });

                for (ColeccionOutputDTO coleccion : colecciones) {
                    csvWriter.writeNext(new String[]{
                            getSafeString(coleccion.getNombre()),
                            getSafeString(coleccion.getProvinciaConMasHechos()),
                            getSafeString(coleccion.getHorarioConMasHechos())
                    });
                }

                return outputStream.toByteArray();

            } catch (IOException e) {
                throw new RuntimeException("Error al generar CSV de colecciones", e);
            }
        }

        @Override
        public byte[] exportarCategoriasACsv(List<CategoriaOutputDTO> categorias) {
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                 OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
                 CSVWriter csvWriter = new CSVWriter(writer)) {
                outputStream.write(0xEF);
                outputStream.write(0xBB);
                outputStream.write(0xBF);

                csvWriter.writeNext(new String[]{
                        "Categoría",
                        "Cantidad de Hechos",
                        "Horario con Más Hechos"
                });

                for (CategoriaOutputDTO categoria : categorias) {
                    csvWriter.writeNext(new String[]{
                            getSafeString(categoria.getNombreCategoria()),
                            getSafeInteger(categoria.getCantidadDeHechos()),
                            getSafeString(categoria.getHorarioConMasHechos())
                    });
                }

                return outputStream.toByteArray();

            } catch (IOException e) {
                throw new RuntimeException("Error al generar CSV de categorías", e);
            }
        }

        private String getSafeString(String value) {
            return value != null ? value : "";
        }

        private String getSafeInteger(Integer value) {
            return value != null ? value.toString() : "0";
        }
    }

