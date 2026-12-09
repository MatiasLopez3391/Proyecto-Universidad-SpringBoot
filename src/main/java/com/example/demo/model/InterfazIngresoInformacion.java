package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Representa la Interfaz de Ingreso de Información utilizada
 * durante el proceso de recolección.
 *
 * <p>Describe los canales y herramientas concretas empleados para
 * capturar datos: formularios en línea, comentarios abiertos,
 * plataformas de software, etc.</p>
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
@Entity @Table(name = "interfaz_ingreso_informacion")
@Getter @Setter @NoArgsConstructor
public class InterfazIngresoInformacion extends Base {

    /**
     * Canal de comentarios abiertos habilitado en línea.
     * Ejemplo: {@code "Foro abierto en campus virtual"}.
     */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String comentariosAbiertosEnLinea;

    /**
     * Formulario en línea usado para la recolección.
     * Ejemplo: {@code "Google Forms con 15 preguntas estructuradas"}.
     */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String formularioEnLinea;

    /**
     * Plataforma de software de soporte para el ingreso de datos.
     * Ejemplo: {@code "Moodle + Google Workspace"}.
     */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String plataformaDeSoftware;

    /** Proceso de recolección al que pertenece esta interfaz. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recoleccion_id")
    @JsonIgnore
    private RecoleccionDeInformacion recoleccion;

    /** Problemas registrados por esta interfaz. */
    @BloqueaEliminacion(singular = "problema", plural = "problemas")
    @ManyToMany(mappedBy = "interfaces", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Problemas> problemas;

    /** Necesidades registradas por esta interfaz. */
    @BloqueaEliminacion(singular = "necesidad", plural = "necesidades")
    @ManyToMany(mappedBy = "interfaces", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Necesidades> necesidades;

    @Override
    public String getEtiqueta() {
        return plataformaDeSoftware;
    }
}
