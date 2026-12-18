package com.example.demo.mapper;

import com.example.demo.dto.docente.PersonalDocenteEntrada;
import com.example.demo.dto.docente.PersonalDocenteRespuesta;
import com.example.demo.model.PersonalDocente;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link PersonalDocente} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface PersonalDocenteMapper
        extends MapeadorDeRecurso<PersonalDocente, PersonalDocenteEntrada, PersonalDocenteRespuesta> {
}
