package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

/**
 * Área de conocimiento que puede dominar un {@link PersonalDocente}.
 *
 * <p>Es un catálogo compartido: varios docentes dominan el mismo
 * conocimiento ({@code ManyToMany}, tabla {@code docente_conocimiento}).</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "conocimiento")
@Getter @Setter @NoArgsConstructor
public class Conocimiento extends Catalogo {

    /** Docentes que dominan este conocimiento. */
    @BloqueaEliminacion(singular = "docente", plural = "docentes")
    @ManyToMany(mappedBy = "conocimientos", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<PersonalDocente> docentes;
}
