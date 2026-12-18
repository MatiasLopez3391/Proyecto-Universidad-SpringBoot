package com.example.demo.mapper;

import com.example.demo.dto.Recurso;
import com.example.demo.model.Base;
import org.mapstruct.BeanMapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

/**
 * Conversiones de un recurso de la API entre su entidad y sus DTOs.
 * MapStruct genera la implementación de cada mapper concreto al compilar.
 *
 * <p>Hacia los DTOs ({@link #aRespuesta}, {@link #aEntrada}) cada campo del
 * record se tiene que completar. Hacia la entidad ({@link #aplicar}) cada
 * campo de la entrada se tiene que usar; los campos de
 * la entidad que la API no edita (el id, los lados inversos de las
 * relaciones) no se tocan.</p>
 *
 * @param <E> entidad
 * @param <I> DTO de entrada (lo que recibe un POST o un PATCH)
 * @param <O> DTO de respuesta (lo que devuelve la API)
 *
 * @author Matías López
 * @since 2026
 */
public interface MapeadorDeRecurso<E extends Base, I extends Record, O extends Recurso> {

    /** Arma la respuesta de la API para un registro. */
    O aRespuesta(E entidad);

    /** Expresa el estado actual de un registro como entrada: es la base sobre la que se aplica un PATCH. */
    I aEntrada(E entidad);

    /**
     * Copia los datos de la entrada sobre una entidad, nueva o existente. Las
     * relaciones ya tienen que estar verificadas ({@link Referencias#verificar}).
     */
    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE, unmappedSourcePolicy = ReportingPolicy.ERROR)
    void aplicar(I entrada, @MappingTarget E entidad);
}
