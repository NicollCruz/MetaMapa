package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.services.implementacion.ConsensoRegistry;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.Console;


@SpringBootApplication
@EnableScheduling
public class AgregadorApplication {

    public static void main(String[] args) {
       SpringApplication.run(AgregadorApplication.class, args);
    }

}



