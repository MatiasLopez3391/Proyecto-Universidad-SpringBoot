package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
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

    /**
     * Texto corto que identifica al registro ante el usuario, por ejemplo
     * el nombre de una universidad o de un estudiante.
     *
     * <p>La API lo incluye en cada registro y en las relaciones, que se
     * devuelven como {@code {"id": 1, "etiqueta": "UNCuyo"}}. Es de solo
     * lectura: si llega en un pedido, se ignora.</p>
     *
     * @return la etiqueta del registro
     */
    @JsonProperty(value = "etiqueta", access = JsonProperty.Access.READ_ONLY)
    public abstract String getEtiqueta();

    /**
     * Acorta un texto largo para usarlo como etiqueta.
     *
     * @param texto texto original, puede ser {@code null}
     * @return el texto con 60 caracteres como máximo
     */
    protected static String recortar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= 60 ? texto : texto.substring(0, 57) + "...";
    }
}
