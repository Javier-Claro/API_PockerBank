package com.API.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación Spring Boot de PocketBank.
 * Inicia el servidor y carga toda la configuración necesaria.
 */
@SpringBootApplication
public class Inicio {

	public static void main(String[] args) {
		SpringApplication.run(Inicio.class, args);
	}
}
