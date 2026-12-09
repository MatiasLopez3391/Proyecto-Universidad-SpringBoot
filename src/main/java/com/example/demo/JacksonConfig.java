package com.example.demo;

import com.example.demo.config.ReferenciasModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración del serializador JSON (Jackson 3).
 *
 * <p>No reemplaza el {@code JsonMapper} de Spring Boot: le agrega un módulo.
 * Boot registra en su mapper todos los beans de tipo {@code JacksonModule},
 * y así se conservan sus ajustes (por ejemplo, el formato RFC 9457 de
 * {@code ProblemDetail}) y las propiedades {@code spring.jackson.*} de
 * {@code application.properties}.</p>
 *
 * @author Matías López
 * @version 2.0
 * @since 2026
 */
@Configuration
public class JacksonConfig {

    /**
     * Devuelve las relaciones entre entidades como {@code {id, etiqueta}}.
     *
     * @return el módulo que Boot registra en su {@code JsonMapper}
     */
    @Bean
    public ReferenciasModule referenciasModule() {
        return new ReferenciasModule();
    }
}
