package com.example.demo.model;

import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Base de las entidades de catálogo: una lista de nombres que otras
 * entidades eligen, como las {@link Carrera} o los {@link Conocimiento}.
 *
 * <p>Existen para cumplir la primera forma normal: en lugar de guardar
 * "Medicina, Derecho" en una sola columna, cada valor es un registro y se
 * relaciona con muchos a muchos. El nombre no se repite, sin distinguir
 * mayúsculas (índice único en la base y verificación en el servicio).</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@MappedSuperclass
@Getter @Setter @NoArgsConstructor
public abstract class Catalogo extends Base {

    /** Nombre del elemento del catálogo, único sin distinguir mayúsculas. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String nombre;

    @Override
    public String getEtiqueta() {
        return nombre;
    }
}
