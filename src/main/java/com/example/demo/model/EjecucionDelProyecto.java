package com.example.demo.model;

import com.example.demo.exception.DatosInvalidosException;
import com.example.demo.exception.TransicionDeEstadoException;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.Arrays;
import java.util.List;

/**
 * Representa la fase de Ejecución de un Proyecto de Grado.
 *
 * <p>Modela el trabajo concreto sobre un proyecto: participantes,
 * recursos y estado de avance. No puede existir sin un
 * {@link ProyectoDeGrado} asociado (composición).</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code OneToOne} con {@link ProyectoDeGrado}.</li>
 *   <li>{@code ManyToMany} con {@link PersonalDocente}
 *       (tabla {@code ejecucion_docente}).</li>
 *   <li>{@code OneToMany} con {@link Estudiante}.</li>
 *   <li>{@code OneToOne} con {@link Resultados}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "ejecucion_del_proyecto")
@Getter @Setter @NoArgsConstructor
public class EjecucionDelProyecto extends Base {

    /**
     * Estado actual del proyecto. Se guarda y viaja en el JSON con el nombre
     * de la constante, por ejemplo {@code "EN_CURSO"}.
     *
     * <p>Toda ejecución empieza pendiente, y el estado solo cambia con las
     * acciones ({@link #comenzarDesarrolloDelProyecto()}, etc.). Ver
     * {@link #rechazarCambioDeEstado(EstadoEjecucion)}.</p>
     */
    @NotNull(message = "es obligatorio")
    @Enumerated(EnumType.STRING)
    @Setter(AccessLevel.NONE)
    private EstadoEjecucion estado = EstadoEjecucion.PENDIENTE;

    /** Cantidad de recursos disponibles para la ejecución. */
    @Min(value = 0, message = "no pueden ser negativos")
    private int recursosDisponibles;

    /** Proyecto de grado al que pertenece esta ejecución. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proyecto_de_grado_id")
    private ProyectoDeGrado proyectoDeGrado;

    /** Docentes que participan activamente en esta ejecución. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "ejecucion_docente",
        joinColumns = @JoinColumn(name = "ejecucion_id"),
        inverseJoinColumns = @JoinColumn(name = "docente_id")
    )
    private List<PersonalDocente> docentes;

    /** Estudiantes que participan en esta ejecución. */
    @BloqueaEliminacion(singular = "estudiante", plural = "estudiantes")
    @OneToMany(mappedBy = "ejecucion", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Estudiante> estudiantes;

    /** Resultados generados al avanzar o finalizar la ejecución. */
    @Composicion("resultado")
    // Lado inverso: se modifica desde la otra entidad.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @OneToOne(mappedBy = "ejecucion", cascade = CascadeType.REMOVE)
    private Resultados resultados;

    /**
     * Jackson lo usa cuando el JSON de un alta o una edición trae {@code "estado"}.
     *
     * <p>El estado solo cambia con las acciones, así que un valor distinto del
     * actual se rechaza con un mensaje que lo explica. El mismo valor se
     * acepta: así se puede reenviar un registro tal como lo devolvió la API.</p>
     *
     * @param recibido estado que vino en el JSON
     * @throws DatosInvalidosException si es distinto del estado actual (400)
     */
    @JsonSetter("estado")
    private void rechazarCambioDeEstado(EstadoEjecucion recibido) {
        if (recibido != estado) {
            throw new DatosInvalidosException("El estado no se edita directamente: "
                    + "usa las acciones comenzar, pausar, reanudar, finalizar o cancelar.");
        }
    }

    /** Pasa de Pendiente a En curso. */
    public void comenzarDesarrolloDelProyecto() {
        aplicar(AccionEjecucion.COMENZAR);
    }

    /** Pasa de En curso a Pausado. */
    public void pausarDesarrolloDelProyecto() {
        aplicar(AccionEjecucion.PAUSAR);
    }

    /** Pasa de Pausado a En curso. */
    public void reanudarDesarrolloDelProyecto() {
        aplicar(AccionEjecucion.REANUDAR);
    }

    /** Pasa de En curso a Finalizado. */
    public void finalizarDesarrolloDelProyecto() {
        aplicar(AccionEjecucion.FINALIZAR);
    }

    /** Pasa de Pendiente, En curso o Pausado a Cancelado. */
    public void cancelarDesarrolloDelProyecto() {
        aplicar(AccionEjecucion.CANCELAR);
    }

    /**
     * Acciones que se pueden aplicar en el estado actual. El frontend las usa
     * para mostrar solo los botones válidos.
     *
     * @return por ejemplo {@code [PAUSAR, FINALIZAR, CANCELAR]} para una ejecución en curso
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public List<AccionEjecucion> getAccionesDisponibles() {
        return Arrays.stream(AccionEjecucion.values())
                .filter(accion -> accion.sePuedeAplicarDesde(estado))
                .toList();
    }

    private void aplicar(AccionEjecucion accion) {
        if (!accion.sePuedeAplicarDesde(estado)) {
            throw new TransicionDeEstadoException("No se puede " + accion.getVerbo()
                    + " la ejecución porque su estado es «" + estado.getDescripcion() + "».");
        }
        estado = accion.getDestino();
    }

    @Override
    public String getEtiqueta() {
        return proyectoDeGrado != null
                ? "Ejecución de: " + recortar(proyectoDeGrado.getTitulo())
                : "Ejecución " + getId();
    }
}
