package com.example.demo.model;

import com.example.demo.exception.TransicionDeEstadoException;
import jakarta.persistence.*;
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
     * acciones ({@link #comenzarDesarrolloDelProyecto()}, etc.): no tiene
     * setter, y la API rechaza un estado distinto del actual (ver
     * {@code EjecucionDelProyectoServiceImpl}).</p>
     */
    @Enumerated(EnumType.STRING)
    @Setter(AccessLevel.NONE)
    private EstadoEjecucion estado = EstadoEjecucion.PENDIENTE;

    /** Cantidad de recursos disponibles para la ejecución. */
    private int recursosDisponibles;

    /** Proyecto de grado al que pertenece esta ejecución; obligatorio (participación total). */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proyecto_de_grado_id", nullable = false)
    private ProyectoDeGrado proyectoDeGrado;

    /** Docentes que participan activamente en esta ejecución. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "ejecucion_docente",
        joinColumns = @JoinColumn(name = "ejecucion_id"),
        inverseJoinColumns = @JoinColumn(name = "docente_id")
    )
    private List<PersonalDocente> docentes;

    /** Resultados generados al avanzar o finalizar la ejecución. */
    @Composicion("resultado")
    @OneToOne(mappedBy = "ejecucion", cascade = CascadeType.REMOVE)
    private Resultados resultados;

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
