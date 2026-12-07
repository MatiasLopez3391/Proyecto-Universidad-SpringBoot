package com.example.demo.service;

import com.example.demo.model.Base;
import com.fasterxml.jackson.databind.JsonNode;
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
     * @throws Exception si ocurre un error de acceso a datos
     */
    List<E> findAll() throws Exception;

    /**
     * Devuelve una página de entidades según los parámetros indicados.
     *
     * @param pageable parámetros de paginación y ordenamiento
     * @return página de entidades
     * @throws Exception si ocurre un error de acceso a datos
     */
    Page<E> findAll(Pageable pageable) throws Exception;

    /**
     * Busca una entidad por su identificador único.
     *
     * @param id identificador del registro buscado
     * @return la entidad encontrada
     * @throws Exception si no existe un registro con ese {@code id}
     */
    E findById(ID id) throws Exception;

    /**
     * Persiste una entidad nueva en la base de datos.
     *
     * @param entity entidad a guardar con sus campos completos
     * @return la entidad guardada con su {@code id} generado
     * @throws Exception si ocurre un error durante la persistencia
     */
    E save(E entity) throws Exception;

    /**
     * Actualiza un registro existente con los nuevos datos provistos.
     *
     * <p>Solo se modifican los campos presentes en {@code cambios}.
     * Los que no vienen en el JSON, incluidas las relaciones, conservan
     * su valor actual. El {@code id} nunca se modifica.</p>
     *
     * @param id      identificador del registro a actualizar
     * @param cambios JSON con los campos a modificar
     * @return la entidad actualizada
     * @throws Exception si el registro no existe o falla la persistencia
     */
    E update(ID id, JsonNode cambios) throws Exception;

    /**
     * Elimina un registro por su identificador único.
     *
     * @param id identificador del registro a eliminar
     * @return {@code true} si se eliminó; {@code false} si no existía
     * @throws Exception si ocurre un error durante la eliminación
     */
    boolean delete(ID id) throws Exception;
}
