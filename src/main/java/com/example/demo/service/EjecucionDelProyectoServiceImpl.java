package com.example.demo.service;

import com.example.demo.exception.DatosInvalidosException;
import com.example.demo.model.AccionEjecucion;
import com.example.demo.model.EstadoEjecucion;
import com.example.demo.dto.ejecucion.EjecucionDelProyectoEntrada;
import com.example.demo.dto.ejecucion.EjecucionDelProyectoRespuesta;
import com.example.demo.model.EjecucionDelProyecto;
import com.example.demo.mapper.EjecucionDelProyectoMapper;
import com.example.demo.repository.EjecucionDelProyectoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio para la entidad {@link EjecucionDelProyecto}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see EjecucionDelProyectoRepository
 */
@Service
public class EjecucionDelProyectoServiceImpl
        extends BaseServiceImpl<EjecucionDelProyecto, EjecucionDelProyectoEntrada, EjecucionDelProyectoRespuesta, Long>
        implements EjecucionDelProyectoService {

    /**
     * Constructor que inyecta el repositorio de {@link EjecucionDelProyecto}.
     *
     * @param repository repositorio JPA para acceso a datos de EjecucionDelProyecto
     * @param mapper     mapper de MapStruct del recurso
     */
    public EjecucionDelProyectoServiceImpl(EjecucionDelProyectoRepository repository, EjecucionDelProyectoMapper mapper) {
        super(repository, mapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EjecucionDelProyectoRespuesta aplicar(Long id, AccionEjecucion accion) {
        EjecucionDelProyecto ejecucion = buscar(id);
        switch (accion) {
            case COMENZAR -> ejecucion.comenzarDesarrolloDelProyecto();
            case PAUSAR -> ejecucion.pausarDesarrolloDelProyecto();
            case REANUDAR -> ejecucion.reanudarDesarrolloDelProyecto();
            case FINALIZAR -> ejecucion.finalizarDesarrolloDelProyecto();
            case CANCELAR -> ejecucion.cancelarDesarrolloDelProyecto();
        }
        // Al terminar la transacción, Hibernate guarda el estado nuevo.
        return mapper.aRespuesta(ejecucion);
    }

    /**
     * El estado no se edita con un alta ni con un PATCH: solo cambia con las
     * acciones. Se acepta el mismo estado que ya tiene (o {@code PENDIENTE} en
     * un alta), así se puede reenviar un registro tal como lo devolvió la API.
     */
    @Override
    protected void validarReglasPropias(EjecucionDelProyectoEntrada entrada, EjecucionDelProyecto actual) {
        EstadoEjecucion vigente = actual != null ? actual.getEstado() : EstadoEjecucion.PENDIENTE;
        if (entrada.estado() != null && entrada.estado() != vigente) {
            throw new DatosInvalidosException("El estado no se edita directamente: "
                    + "usa las acciones comenzar, pausar, reanudar, finalizar o cancelar.");
        }
    }
}
