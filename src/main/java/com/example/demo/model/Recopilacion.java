package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Representa la Recopilación consolidada de los datos recolectados.
 *
 * <p>Filtra y prioriza la información de {@link RecoleccionDeInformacion},
 * destacando los datos con mayor favorabilidad y mayor urgencia.</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code OneToOne} con {@link RecoleccionDeInformacion} (dueño de la FK).</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "recopilacion")
@Getter @Setter @NoArgsConstructor
public class Recopilacion extends Base {

    /** Datos con mayor consenso o apoyo entre los relevados. */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String datosMayorFavorabilidad;

    /** Datos que requieren atención o intervención más inmediata. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String datosMayorUrgencia;

    /** Proceso de recolección del cual provienen estos datos. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recoleccion_id")
    @JsonIgnore
    private RecoleccionDeInformacion recoleccion;

    /** Docentes que participan en la recopilación. */
    @BloqueaEliminacion(singular = "docente", plural = "docentes")
    @OneToMany(mappedBy = "recopilacion", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<PersonalDocente> docentes;

    @Override
    public String getEtiqueta() {
        return recortar(datosMayorUrgencia);
    }
}
