package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

/**
 * Representa el proceso de Recolección de Información sobre las necesidades.
 *
 * <p>Centraliza los datos obtenidos de afectados e interesados.
 * A partir de ella se genera una {@link Recopilacion} con los datos
 * más relevantes y se usa una {@link InterfazIngresoInformacion} como canal.</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code OneToMany} con {@link Necesidades}.</li>
 *   <li>{@code OneToOne} con {@link Recopilacion}.</li>
 *   <li>{@code OneToOne} con {@link InterfazIngresoInformacion}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "recoleccion_de_informacion")
@Getter @Setter @NoArgsConstructor
public class RecoleccionDeInformacion extends Base {

    /** Datos recabados directamente de las personas afectadas por el problema. */
    private String datosDeLosAfectados;

    /** Datos recabados de personas o instituciones interesadas en la solución. */
    private String datosDeLosDirectamenteInteresados;

    /** Resumen consolidado con los datos de mayor relevancia. */
    @BloqueaEliminacion(singular = "recopilación")
    @OneToOne(mappedBy = "recoleccion")
    private Recopilacion recopilacion;

    /** Canal utilizado para el ingreso de la información. */
    @BloqueaEliminacion(singular = "interfaz de ingreso")
    @OneToOne(mappedBy = "recoleccion")
    private InterfazIngresoInformacion interfaz;

    /** Universidad que hizo la recolección. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "universidad_id")
    private Universidad universidad;

    @Override
    public String getEtiqueta() {
        return recortar(datosDeLosAfectados);
    }
}
