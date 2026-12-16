package com.example.demo.service;

import com.example.demo.model.AccionEjecucion;
import com.example.demo.model.EjecucionDelProyecto;
import com.example.demo.repository.EjecucionDelProyectoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio para la entidad {@link EjecucionDelProyecto}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre mediante {@code super(repository)}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see EjecucionDelProyectoRepository
 */
@Service
public class EjecucionDelProyectoServiceImpl extends BaseServiceImpl<EjecucionDelProyecto, Long>
        implements EjecucionDelProyectoService {

    /**
     * Constructor que inyecta el repositorio de {@link EjecucionDelProyecto}.
     *
     * @param repository repositorio JPA para acceso a datos de EjecucionDelProyecto
     */
    public EjecucionDelProyectoServiceImpl(EjecucionDelProyectoRepository repository) {
        super(repository);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EjecucionDelProyecto aplicar(Long id, AccionEjecucion accion) {
        EjecucionDelProyecto ejecucion = buscar(id);
        switch (accion) {
            case COMENZAR -> ejecucion.comenzarDesarrolloDelProyecto();
            case PAUSAR -> ejecucion.pausarDesarrolloDelProyecto();
            case REANUDAR -> ejecucion.reanudarDesarrolloDelProyecto();
            case FINALIZAR -> ejecucion.finalizarDesarrolloDelProyecto();
            case CANCELAR -> ejecucion.cancelarDesarrolloDelProyecto();
        }
        // Al terminar la transacción, Hibernate guarda el estado nuevo.
        return cargarParaRespuesta(ejecucion);
    }
}
