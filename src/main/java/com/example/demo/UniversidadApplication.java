package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada principal de la aplicación <b>Sistema Universidad</b>.
 *
 * <p>Al iniciarse, Spring Boot realiza automáticamente:</p>
 * <ul>
 *   <li>Escaneo de todas las clases {@code @Entity} del classpath.</li>
 *   <li>Creación del esquema H2 en memoria y carga de {@code data.sql}.</li>
 *   <li>Registro de los 13 repositorios JPA.</li>
 *   <li>Levantamiento del servidor Tomcat embebido en el puerto 8080.</li>
 * </ul>
 *
 * <p>La API REST queda disponible en {@code http://localhost:8080/api/v1/}
 * y la consola H2 en {@code http://localhost:8080/h2-console}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
public class UniversidadApplication {

    /**
     * Método principal que arranca el contexto de Spring Boot.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        SpringApplication.run(UniversidadApplication.class, args);
    }
}
