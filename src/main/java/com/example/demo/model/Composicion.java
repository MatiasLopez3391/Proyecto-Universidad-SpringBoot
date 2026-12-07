package com.example.demo.model;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca una composición del diagrama UML (rombo lleno): la parte no existe
 * sin la entidad que la contiene y se elimina con ella.
 *
 * <p>El campo debe llevar además {@code cascade = CascadeType.REMOVE}.
 * Antes de eliminar, {@code BaseServiceImpl} revisa también los registros
 * asociados a la parte, para no dejar registros huérfanos.</p>
 *
 * @author Matías López
 * @since 2026
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Composicion {

    /** Nombre de la parte para los mensajes, por ejemplo {@code "ejecución del proyecto"}. */
    String value();
}
