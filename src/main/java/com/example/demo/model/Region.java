package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

/**
 * Representa una Región geográfica y sociocultural del país.
 *
 * <p>Provee el contexto territorial en el que se identifican los
 * {@link Problemas} y las {@link Necesidades} que los proyectos
 * universitarios buscan resolver.</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code OneToMany} con {@link Necesidades}.</li>
 *   <li>{@code OneToMany} con {@link Problemas}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "region")
@Getter @Setter @NoArgsConstructor
public class Region extends Base {

    /** Aspectos sociales y culturales predominantes en la región. */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String aspectosSocioCulturales;

    /** Características del nivel grupal: comunidades, organizaciones, etc. */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String nivelGrupal;

    /** Características del nivel personal: motivaciones, intereses, etc. */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String nivelPersonal;

    /**
     * Nombre de la parte específica del país.
     * Ejemplo: {@code "Mendoza"}, {@code "San Rafael"}.
     */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String parteEspecificaDelPais;

    /** Necesidades identificadas en esta región. */
    @BloqueaEliminacion(singular = "necesidad", plural = "necesidades")
    @OneToMany(mappedBy = "region", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Necesidades> necesidades;

    /** Problemas identificados en esta región. */
    @BloqueaEliminacion(singular = "problema", plural = "problemas")
    @OneToMany(mappedBy = "region", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Problemas> problemas;

    /** Universidades que interactúan con la región. */
    @BloqueaEliminacion(singular = "universidad", plural = "universidades")
    @ManyToMany(mappedBy = "regiones", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Universidad> universidades;

    @Override
    public String getEtiqueta() {
        return parteEspecificaDelPais;
    }
}
