package com.example.demo.service;

import com.example.demo.dto.carrera.CarreraEntrada;
import com.example.demo.dto.carrera.CarreraRespuesta;
import com.example.demo.model.Carrera;
import com.example.demo.mapper.CarreraMapper;
import com.example.demo.repository.CarreraRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Carrera}.
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see CatalogoServiceImpl
 */
@Service
public class CarreraServiceImpl
        extends CatalogoServiceImpl<Carrera, CarreraEntrada, CarreraRespuesta>
        implements CarreraService {

    /**
     * Constructor que inyecta el repositorio de {@link Carrera}.
     *
     * @param repository repositorio JPA del catálogo
     * @param mapper     mapper de MapStruct del recurso
     */
    public CarreraServiceImpl(CarreraRepository repository, CarreraMapper mapper) {
        super(repository, mapper);
    }
}
