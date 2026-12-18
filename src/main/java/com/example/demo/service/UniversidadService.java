package com.example.demo.service;

import com.example.demo.dto.universidad.UniversidadEntrada;
import com.example.demo.dto.universidad.UniversidadRespuesta;
import com.example.demo.model.Universidad;

/**
 * Contrato de servicio para la entidad {@link Universidad}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see UniversidadServiceImpl
 */
public interface UniversidadService
        extends BaseService<UniversidadEntrada, UniversidadRespuesta, Long> {
}
