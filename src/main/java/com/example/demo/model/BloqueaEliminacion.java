package com.example.demo.model;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca una relación inversa cuyos registros impiden eliminar la entidad.
 *
 * <p>Antes de borrar, {@code BaseServiceImpl} revisa cada campo con esta
 * anotación. Si alguno tiene registros asociados, rechaza la eliminación e
 * indica cuántos hay, para que el usuario los reasigne o los elimine primero.</p>
 *
 * <p>Ejemplo: una universidad con estudiantes no se puede borrar hasta
 * pasar esos estudiantes a otra universidad o eliminarlos.</p>
 *
 * @author Matías López
 * @since 2026
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface BloqueaEliminacion {

    /** Nombre de un registro asociado, por ejemplo {@code "estudiante"}. */
    String singular();

    /** Nombre de varios registros asociados; solo para colecciones. */
    String plural() default "";
}
