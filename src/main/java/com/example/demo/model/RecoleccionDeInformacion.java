package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RecoleccionDeInformacion extends Base {

    /** Datos recabados directamente de las personas afectadas por el problema. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String datosDeLosAfectados;

    /** Datos recabados de personas o instituciones interesadas en la solución. */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String datosDeLosDirectamenteInteresados;

    /** Necesidades relevadas durante este proceso. */
    @BloqueaEliminacion(singular = "necesidad", plural = "necesidades")
    @OneToMany(mappedBy = "recoleccion", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Necesidades> necesidades;

    /** Resumen consolidado con los datos de mayor relevancia. */
    @BloqueaEliminacion(singular = "recopilación")
    @OneToOne(mappedBy = "recoleccion")
    @JsonIgnore
    private Recopilacion recopilacion;

    /** Canal utilizado para el ingreso de la información. */
    @BloqueaEliminacion(singular = "interfaz de ingreso")
    @OneToOne(mappedBy = "recoleccion")
    @JsonIgnore
    private InterfazIngresoInformacion interfaz;

    @Override
    public String getEtiqueta() {
        return recortar(datosDeLosAfectados);
    }
}
