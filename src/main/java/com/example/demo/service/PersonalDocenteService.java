package com.example.demo.service;

import com.example.demo.dto.docente.PersonalDocenteEntrada;
import com.example.demo.dto.docente.PersonalDocenteRespuesta;
import com.example.demo.model.PersonalDocente;

/**
 * Contrato de servicio para la entidad {@link PersonalDocente}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see PersonalDocenteServiceImpl
 */
public interface PersonalDocenteService
        extends BaseService<PersonalDocenteEntrada, PersonalDocenteRespuesta, Long> {
}
