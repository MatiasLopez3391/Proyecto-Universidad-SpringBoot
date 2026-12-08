package com.example.demo.model;

/**
 * Estados posibles de la ejecución de un proyecto de grado.
 *
 * <p>Se guarda en la base y viaja en el JSON con el nombre de la constante
 * (por ejemplo {@code "EN_CURSO"}). {@link #getDescripcion()} da el texto
 * para mostrar al usuario.</p>
 *
 * @author Matías López
 * @since 2026
 */
public enum EstadoEjecucion {
    PENDIENTE("Pendiente"),
    EN_CURSO("En curso"),
    PAUSADO("Pausado"),
    FINALIZADO("Finalizado"),
    CANCELADO("Cancelado");

    private final String descripcion;

    EstadoEjecucion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** @return el texto para mostrar, por ejemplo {@code "En curso"} */
    public String getDescripcion() {
        return descripcion;
    }
}
