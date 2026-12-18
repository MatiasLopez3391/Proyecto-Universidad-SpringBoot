package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

/**
 * Carrera que puede ofrecer una {@link Universidad}.
 *
 * <p>Es un catálogo compartido: la misma carrera la ofrecen varias
 * universidades ({@code ManyToMany}, tabla {@code universidad_carrera}).</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "carrera")
@Getter @Setter @NoArgsConstructor
public class Carrera extends Catalogo {

    /** Universidades que ofrecen la carrera. */
    @BloqueaEliminacion(singular = "universidad", plural = "universidades")
    @ManyToMany(mappedBy = "carreras", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Universidad> universidades;
}
