package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

/**
 * Representa un Problema identificado en una Región.
 *
 * <p>Los problemas son situaciones negativas detectadas en el contexto
 * social que dan origen a las {@link Necesidades} que los proyectos
 * universitarios buscan atender.</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code ManyToOne} con {@link Region}.</li>
 *   <li>{@code OneToMany} con {@link Necesidades}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "problemas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Problemas extends Base {

    /** Descripción detallada del problema identificado. */
    private String definir;

    /** Región en la que se manifiesta este problema. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id")
    private Region region;

    /** Necesidades que surgen a partir de este problema. */
    @BloqueaEliminacion(singular = "necesidad", plural = "necesidades")
    @OneToMany(mappedBy = "problema", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Necesidades> necesidades;

    @Override
    public String getEtiqueta() {
        return recortar(definir);
    }
}
