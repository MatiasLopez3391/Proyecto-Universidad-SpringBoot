package com.example.demo.mapper;

import com.example.demo.dto.IdRef;
import com.example.demo.dto.Ref;
import com.example.demo.exception.DatosInvalidosException;
import com.example.demo.model.Base;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.mapstruct.TargetType;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;

/**
 * Convierte las relaciones entre entidades y referencias.
 *
 * <p>Hacia la API, cada entidad relacionada sale como {@link Ref}
 * ({@code {id, etiqueta}}) o, en una entrada, como {@link IdRef}
 * ({@code {id}}). Desde la API, cada {@link IdRef} se convierte en la entidad
 * real. MapStruct usa estos métodos en todos los mappers (ver
 * {@link ConfiguracionDeMapeo}).</p>
 *
 * @author Matías López
 * @since 2026
 */
@Component
public class Referencias {

    @PersistenceContext
    private EntityManager entityManager;

    /** Una entidad relacionada como {@code {id, etiqueta}}. */
    public Ref aRef(Base entidad) {
        return entidad == null ? null : new Ref(entidad.getId(), entidad.getEtiqueta());
    }

    /** Una entidad relacionada como {@code {id}}: no hace falta cargarla para leer su id. */
    public IdRef aIdRef(Base entidad) {
        return entidad == null ? null : new IdRef(entidad.getId());
    }

    /**
     * La entidad a la que apunta una referencia. {@link #verificar} ya comprobó
     * que existe y la dejó en el contexto de persistencia, así que no consulta
     * la base otra vez.
     */
    public <T extends Base> T resolver(IdRef referencia, @TargetType Class<T> tipo) {
        return referencia == null ? null : entityManager.find(tipo, referencia.id());
    }

    /**
     * Comprueba que cada referencia de una entrada tenga id y apunte a un
     * registro que existe, antes de convertirla en entidad.
     *
     * <p>El tipo del registro se toma del campo de la entidad con el mismo
     * nombre: por ejemplo, {@code universidad} en {@code EstudianteEntrada}
     * apunta a una {@code Universidad} porque así está declarado en
     * {@code Estudiante}.</p>
     *
     * @param entrada       DTO de entrada
     * @param claseEntidad  entidad a la que se va a aplicar
     * @throws DatosInvalidosException si falta un id o el registro no existe
     */
    public void verificar(Record entrada, Class<?> claseEntidad) {
        for (RecordComponent componente : entrada.getClass().getRecordComponents()) {
            Object valor = leer(componente, entrada);
            if (valor == null) {
                continue;
            }
            boolean individual = componente.getType() == IdRef.class;
            boolean lista = List.class.isAssignableFrom(componente.getType()) && esListaDeIdRef(componente);
            if (!individual && !lista) {
                continue;
            }
            Class<?> tipo = tipoRelacionado(claseEntidad, componente.getName());
            Collection<?> referencias = individual ? List.of(valor) : (Collection<?>) valor;
            for (Object referencia : referencias) {
                comprobar((IdRef) referencia, tipo, componente.getName());
            }
        }
    }

    private void comprobar(IdRef referencia, Class<?> tipo, String campo) {
        String nombreCampo = campo.replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase();
        if (referencia == null || referencia.id() == null) {
            throw new DatosInvalidosException("Falta el id en el campo " + nombreCampo + ".");
        }
        if (entityManager.find(tipo, referencia.id()) == null) {
            throw new DatosInvalidosException("No existe el registro con id " + referencia.id()
                    + " indicado en el campo " + nombreCampo + ".");
        }
    }

    private static boolean esListaDeIdRef(RecordComponent componente) {
        return componente.getGenericType() instanceof ParameterizedType generico
                && generico.getActualTypeArguments()[0] == IdRef.class;
    }

    /** La clase de la entidad a la que apunta el campo {@code nombre} de la entidad. */
    private static Class<?> tipoRelacionado(Class<?> claseEntidad, String nombre) {
        for (Class<?> clase = claseEntidad; clase != null; clase = clase.getSuperclass()) {
            for (Field campo : clase.getDeclaredFields()) {
                if (campo.getName().equals(nombre)) {
                    Type tipo = campo.getGenericType();
                    if (tipo instanceof ParameterizedType generico) {
                        return (Class<?>) generico.getActualTypeArguments()[0];
                    }
                    return campo.getType();
                }
            }
        }
        throw new IllegalStateException(claseEntidad.getSimpleName() + " no tiene el campo " + nombre);
    }

    private static Object leer(RecordComponent componente, Record entrada) {
        try {
            return componente.getAccessor().invoke(entrada);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No se pudo leer " + componente.getName(), e);
        }
    }
}
