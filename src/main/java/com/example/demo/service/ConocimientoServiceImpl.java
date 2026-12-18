package com.example.demo.service;

import com.example.demo.dto.conocimiento.ConocimientoEntrada;
import com.example.demo.dto.conocimiento.ConocimientoRespuesta;
import com.example.demo.model.Conocimiento;
import com.example.demo.mapper.ConocimientoMapper;
import com.example.demo.repository.ConocimientoRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Conocimiento}.
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see CatalogoServiceImpl
 */
@Service
public class ConocimientoServiceImpl
        extends CatalogoServiceImpl<Conocimiento, ConocimientoEntrada, ConocimientoRespuesta>
        implements ConocimientoService {

    /**
     * Constructor que inyecta el repositorio de {@link Conocimiento}.
     *
     * @param repository repositorio JPA del catálogo
     * @param mapper     mapper de MapStruct del recurso
     */
    public ConocimientoServiceImpl(ConocimientoRepository repository, ConocimientoMapper mapper) {
        super(repository, mapper);
    }
}
