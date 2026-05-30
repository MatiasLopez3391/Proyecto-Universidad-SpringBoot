package com.example.demo.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;

/**
 * Clase base abstracta compartida por todas las entidades del sistema.
 *
 * <p>Con {@code @MappedSuperclass}, Hibernate incluye el campo {@code id}
 * en la tabla de cada entidad hija sin crear una tabla propia para esta clase,
 * evitando repetir la declaración del identificador en cada entidad.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@MappedSuperclass
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public abstract class Base implements Serializable {

    /**
     * Identificador único de la entidad, generado automáticamente
     * por la base de datos mediante estrategia {@code IDENTITY}.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
