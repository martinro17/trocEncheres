package fr.eni.trocencheres;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TrocencheresApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrocencheresApplication.class, args);
    }

}
