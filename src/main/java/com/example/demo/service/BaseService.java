package com.example.demo.service;

import com.example.demo.dto.Recurso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tools.jackson.databind.JsonNode;

import java.io.Serializable;
import java.util.List;

/**
 * Contrato genérico de servicio para operaciones CRUD sobre un recurso.
 *
 * <p>Recibe y devuelve DTOs, nunca entidades: el formato de la API está en
 * los records de cada recurso (paquete {@code dto}) y no depende de cómo se
 * guardan los datos. {@link BaseServiceImpl} provee la implementación por
 * defecto.</p>
 *
 * @param <I>  DTO de entrada (lo que recibe un POST o un PATCH)
 * @param <O>  DTO de respuesta (lo que devuelve la API)
 * @param <ID> tipo del identificador, generalmente {@code Long}
 *
 * @author Matías López
 * @version 2.0
 * @since 2026
 * @see BaseServiceImpl
 */
public interface BaseService<I extends Record, O extends Recurso, ID extends Serializable> {

    /**
     * Devuelve todos los registros, ordenados por id.
     *
     * @return lista de registros, vacía si no hay
     */
    List<O> findAll();

    /**
     * Devuelve una página de registros, ordenada por id salvo que se pida otro orden.
     *
     * @param pageable número de página, tamaño y orden
     * @return la página pedida
     */
    Page<O> findAll(Pageable pageable);

    /**
     * Busca un registro por su identificador.
     *
     * @param id identificador del registro
     * @return el registro encontrado
     */
    O findById(ID id);

    /**
     * Crea un registro nuevo. Los campos que el JSON no trae toman el valor
     * inicial del registro (por ejemplo, {@code 0} en un número).
     *
     * @param cuerpo JSON con los datos del registro, con la forma del DTO de entrada
     * @return el registro creado, con su id
     */
    O save(JsonNode cuerpo);

    /**
     * Modifica un registro existente con la semántica de JSON Merge Patch
     * (RFC 7396): solo cambian los campos presentes en {@code cambios}; los
     * que no vienen en el JSON, incluidas las relaciones, conservan su valor;
     * un campo en {@code null} se borra (si es obligatorio, la validación lo
     * rechaza). Las listas se reemplazan completas.
     *
     * @param id      identificador del registro a modificar
     * @param cambios JSON con los campos a modificar
     * @return el registro modificado
     */
    O update(ID id, JsonNode cambios);

    /**
     * Elimina un registro.
     *
     * @param id identificador del registro a eliminar
     */
    void delete(ID id);
}
