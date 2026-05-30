package com.example.demo.service;

import com.example.demo.model.EjecucionDelProyecto;

/**
 * Contrato de servicio para la entidad {@link EjecucionDelProyecto}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see EjecucionDelProyectoServiceImpl
 */
public interface EjecucionDelProyectoService extends BaseService<EjecucionDelProyecto, Long> {
}
