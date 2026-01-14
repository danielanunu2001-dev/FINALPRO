package com.voyageconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée principal de l'application VoyageConnect.
 * 
 * Cette classe configure et lance l'application Spring Boot pour l'agence de voyage.
 * Elle combine une architecture SSR (JSP) avec des API REST pour les fonctionnalités AJAX.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@SpringBootApplication
public class VoyageConnectApplication {

    public static void main(String[] args) {
        SpringApplication.run(VoyageConnectApplication.class, args);
    }

}
