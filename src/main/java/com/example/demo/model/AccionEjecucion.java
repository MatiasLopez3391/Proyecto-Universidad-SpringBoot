package com.example.demo.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Acciones que cambian el estado de una {@link EjecucionDelProyecto}.
 *
 * <p>Es la única definición de las transiciones permitidas: la usan los
 * métodos de la ejecución para validar cada cambio y la API para informar
 * qué acciones están disponibles en cada momento.</p>
 *
 * <pre>
 * Pendiente ──comenzar──▶ En curso ──finalizar──▶ Finalizado
 *                          │    ▲
 *                     pausar    reanudar
 *                          ▼    │
 *                         Pausado
 *
 * Pendiente, En curso o Pausado ──cancelar──▶ Cancelado
 * </pre>
 *
 * @author Matías López
 * @since 2026
 */
public enum AccionEjecucion {

    COMENZAR("comenzar", EstadoEjecucion.EN_CURSO, EnumSet.of(EstadoEjecucion.PENDIENTE)),
    PAUSAR("pausar", EstadoEjecucion.PAUSADO, EnumSet.of(EstadoEjecucion.EN_CURSO)),
    REANUDAR("reanudar", EstadoEjecucion.EN_CURSO, EnumSet.of(EstadoEjecucion.PAUSADO)),
    FINALIZAR("finalizar", EstadoEjecucion.FINALIZADO, EnumSet.of(EstadoEjecucion.EN_CURSO)),
    CANCELAR("cancelar", EstadoEjecucion.CANCELADO,
            EnumSet.of(EstadoEjecucion.PENDIENTE, EstadoEjecucion.EN_CURSO, EstadoEjecucion.PAUSADO));

    private final String verbo;
    private final EstadoEjecucion destino;
    private final Set<EstadoEjecucion> desde;

    AccionEjecucion(String verbo, EstadoEjecucion destino, Set<EstadoEjecucion> desde) {
        this.verbo = verbo;
        this.destino = destino;
        this.desde = desde;
    }

    /** @return el verbo en infinitivo, por ejemplo {@code "finalizar"} */
    public String getVerbo() {
        return verbo;
    }

    /** @return el estado en el que queda la ejecución después de la acción */
    public EstadoEjecucion getDestino() {
        return destino;
    }

    /**
     * @param estado estado actual de la ejecución
     * @return si la acción se puede aplicar desde ese estado
     */
    public boolean sePuedeAplicarDesde(EstadoEjecucion estado) {
        return desde.contains(estado);
    }
}
