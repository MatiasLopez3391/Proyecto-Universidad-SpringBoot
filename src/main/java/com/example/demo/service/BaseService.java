package com.example.demo.service;

import com.example.demo.model.Base;
import tools.jackson.databind.JsonNode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.io.Serializable;
import java.util.List;

/**
 * Contrato genérico de servicio para operaciones CRUD sobre cualquier entidad.
 *
 * <p>Define las seis operaciones fundamentales que todo servicio
 * del sistema debe implementar. {@link BaseServiceImpl} provee la
 * implementación por defecto; cada servicio concreto puede sobrescribir
 * métodos si necesita lógica de negocio adicional.</p>
 *
 * @param <E>  tipo de la entidad, debe extender {@link Base}
 * @param <ID> tipo del identificador, generalmente {@code Long}
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 */
public interface BaseService<E extends Base, ID extends Serializable> {

    /**
     * Devuelve la lista completa de entidades sin paginar.
     *
     * @return lista con todos los registros existentes
     */
    List<E> findAll();

    /**
     * Devuelve una página de entidades según los parámetros indicados.
     *
     * @param pageable parámetros de paginación y ordenamiento
     * @return página de entidades
     */
    Page<E> findAll(Pageable pageable);

    /**
     * Busca una entidad por su identificador único.
     *
     * @param id identificador del registro buscado
     * @return la entidad encontrada
     * @throws com.example.demo.exception.RecursoNoEncontradoException si no existe
     */
    E findById(ID id);

    /**
     * Persiste una entidad nueva en la base de datos.
     *
     * @param entity entidad a guardar con sus campos completos
     * @return la entidad guardada con su {@code id} generado
     */
    E save(E entity);

    /**
     * Actualiza un registro existente con los nuevos datos provistos.
     *
     * <p>Sigue la semántica de JSON Merge Patch (RFC 7396): solo se modifican
     * los campos presentes en {@code cambios}; los que no vienen en el JSON,
     * incluidas las relaciones, conservan su valor actual, y un campo en
     * {@code null} se borra (si es obligatorio, la validación lo rechaza).
     * Las listas se reemplazan completas. El {@code id} nunca se modifica.</p>
     *
     * @param id      identificador del registro a actualizar
     * @param cambios JSON con los campos a modificar
     * @return la entidad actualizada
     */
    E update(ID id, JsonNode cambios);

    /**
     * Elimina un registro por su identificador único.
     *
     * @param id identificador del registro a eliminar
     * @throws com.example.demo.exception.RecursoNoEncontradoException si no existe
     * @throws com.example.demo.exception.EntidadEnUsoException si tiene registros asociados
     */
    void delete(ID id);
}
