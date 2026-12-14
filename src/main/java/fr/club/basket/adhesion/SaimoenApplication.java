package fr.club.basket.adhesion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée Spring Boot.
 * <p>
 * Le package {@code domain} n'a aucune dépendance vers Spring : seule cette classe
 * (couche application / infrastructure) connaît le framework.
 */
@SpringBootApplication
public class SaimoenApplication {

    public static void main(String[] args) {
        SpringApplication.run(SaimoenApplication.class, args);
    }
}
