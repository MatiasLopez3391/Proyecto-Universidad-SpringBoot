package com.example.demo.service;

import com.example.demo.dto.problema.ProblemasEntrada;
import com.example.demo.dto.problema.ProblemasRespuesta;
import com.example.demo.model.Problemas;

/**
 * Contrato de servicio para la entidad {@link Problemas}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see ProblemasServiceImpl
 */
public interface ProblemasService
        extends BaseService<ProblemasEntrada, ProblemasRespuesta, Long> {
}
