package com.gestionformation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GestionFormationApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionFormationApplication.class, args);
    }
}
