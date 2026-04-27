package ar.edu.utn.frba.dds;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ServicioDeEstadisticas {
    public static void main(String[] args) {
            SpringApplication.run(ServicioDeEstadisticas.class, args);
    }
}