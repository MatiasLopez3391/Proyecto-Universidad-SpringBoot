package com.example.demo.service;

import com.example.demo.dto.Recurso;
import com.example.demo.exception.DatosInvalidosException;
import com.example.demo.exception.EntidadEnUsoException;
import com.example.demo.exception.RecursoNoEncontradoException;
import com.example.demo.exception.ValidacionException;
import com.example.demo.mapper.MapeadorDeRecurso;
import com.example.demo.mapper.Referencias;
import com.example.demo.model.Base;
import com.example.demo.model.BloqueaEliminacion;
import com.example.demo.model.Composicion;
import com.example.demo.repository.BaseRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.hibernate.Hibernate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.GenericTypeResolver;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Implementación abstracta y genérica del contrato {@link BaseService}.
 *
 * <p>Recibe y devuelve DTOs: cada recurso tiene un record de entrada
 * ({@code I}, lo que acepta un POST o un PATCH) y uno de respuesta ({@code O}).
 * Las entidades no salen de esta capa. La conversión la hace el mapper de
 * MapStruct de cada recurso, siempre dentro de la transacción, así que la
 * respuesta nunca necesita cargar datos con la sesión de Hibernate cerrada.</p>
 *
 * <p>Todos los métodos usan {@code @Transactional(rollbackFor = Exception.class)}
 * de Spring: si algo falla, incluso con una excepción comprobada, se deshacen
 * todos los cambios de la transacción.</p>
 *
 * <p>Los errores se lanzan como excepciones propias
 * ({@link RecursoNoEncontradoException}, {@link DatosInvalidosException},
 * {@link ValidacionException}, {@link EntidadEnUsoException}) que
 * {@code ManejadorDeErrores} traduce al código HTTP correspondiente.</p>
 *
 * @param <E>  entidad
 * @param <I>  DTO de entrada
 * @param <O>  DTO de respuesta
 * @param <ID> tipo del identificador, generalmente {@code Long}
 *
 * @author Matías López
 * @version 2.0
 * @since 2026
 * @see BaseService
 * @see MapeadorDeRecurso
 */
public abstract class BaseServiceImpl<E extends Base, I extends Record, O extends Recurso, ID extends Serializable>
        implements BaseService<I, O, ID> {

    /** Repositorio de la entidad. */
    protected final BaseRepository<E, ID> baseRepository;

    /** Conversiones entre la entidad y sus DTOs. */
    protected final MapeadorDeRecurso<E, I, O> mapper;

    /** Clase de la entidad y del DTO de entrada, leídas de los parámetros de tipo de la subclase. */
    private final Class<E> claseEntidad;
    private final Class<I> claseEntrada;

    /**
     * @param baseRepository repositorio JPA de la entidad concreta
     * @param mapper         mapper de MapStruct del recurso
     */
    @SuppressWarnings("unchecked") // los tipos vienen de la declaración de la subclase
    protected BaseServiceImpl(BaseRepository<E, ID> baseRepository, MapeadorDeRecurso<E, I, O> mapper) {
        this.baseRepository = baseRepository;
        this.mapper = mapper;
        Class<?>[] tipos = GenericTypeResolver.resolveTypeArguments(getClass(), BaseServiceImpl.class);
        this.claseEntidad = (Class<E>) tipos[0];
        this.claseEntrada = (Class<I>) tipos[1];
    }

    /** Conversor JSON de Spring, usado para combinar un PATCH con el estado actual. */
    private ObjectMapper objectMapper;

    @Autowired
    public void setObjectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /** Validador de Bean Validation (las anotaciones @NotBlank, @Min, etc. de los DTOs de entrada). */
    private Validator validator;

    @Autowired
    public void setValidator(Validator validator) {
        this.validator = validator;
    }

    /** Verifica y resuelve las referencias {@code {id}} de las entradas. */
    private Referencias referencias;

    @Autowired
    public void setReferencias(Referencias referencias) {
        this.referencias = referencias;
    }

    /** Acceso directo a JPA, usado por las reglas de las relaciones uno a uno. */
    @PersistenceContext
    protected EntityManager entityManager;

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public List<O> findAll() {
        return baseRepository.findAll(POR_ID).stream().map(mapper::aRespuesta).toList();
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public Page<O> findAll(Pageable pageable) {
        return baseRepository.findAll(ordenadoPorIdSiNoTieneOrden(pageable)).map(mapper::aRespuesta);
    }

    /**
     * {@inheritDoc}
     * Lanza {@link RecursoNoEncontradoException} (404) si el {@code id} no existe.
     */
    @Override
    @Transactional(readOnly = true)
    public O findById(ID id) {
        return mapper.aRespuesta(buscar(id));
    }

    /**
     * Orden de los listados. Sin un orden explícito, PostgreSQL devuelve las filas
     * en cualquier orden: por ejemplo, un registro editado pasa al final.
     */
    private static final Sort POR_ID = Sort.by("id");

    /** Si el pedido no indica un orden ({@code ?sort=...}), ordena por id. */
    private static Pageable ordenadoPorIdSiNoTieneOrden(Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            return pageable;
        }
        return pageable.isPaged()
                ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), POR_ID)
                : Pageable.unpaged(POR_ID);
    }

    /** Busca un registro por id o lanza {@link RecursoNoEncontradoException} (404). */
    protected E buscar(ID id) {
        return baseRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe ningún registro con id " + id + "."));
    }

    /**
     * {@inheritDoc}
     *
     * <p>Un alta es un parche sobre un registro vacío: los campos que el JSON
     * no trae toman el valor inicial de la entidad (por ejemplo, {@code 0} o
     * el estado {@code PENDIENTE}) y el resto del camino es el mismo que el de
     * {@link #update}. El DTO de entrada no tiene {@code id}: si el JSON lo
     * trae, se ignora y siempre se crea un registro nuevo.</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public O save(JsonNode cuerpo) {
        E nueva = BeanUtils.instantiateClass(claseEntidad);
        guardar(nueva, cuerpo, null);
        return mapper.aRespuesta(baseRepository.save(nueva));
    }

    /**
     * {@inheritDoc}
     *
     * <p>El estado actual del registro se expresa como DTO de entrada, se le
     * aplica el parche ({@link MergePatch}) y el resultado pasa por las mismas
     * validaciones que un alta. Así, editar desde un formulario que no muestra
     * las relaciones no las borra.</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public O update(ID id, JsonNode cambios) {
        E existente = buscar(id);
        guardar(existente, cambios, existente);
        return mapper.aRespuesta(baseRepository.save(existente));
    }

    /**
     * Camino común de un alta y una edición: combina el JSON recibido con el
     * estado de la entidad, lo lee como DTO de entrada, lo valida y lo copia
     * sobre la entidad.
     *
     * @param entidad registro a completar (nuevo o existente)
     * @param cuerpo  JSON recibido
     * @param actual  el registro existente en una edición, {@code null} en un alta
     */
    private void guardar(E entidad, JsonNode cuerpo, E actual) {
        if (!(cuerpo instanceof ObjectNode parche)) {
            throw new DatosInvalidosException("El cuerpo del pedido debe ser un objeto JSON.");
        }
        ObjectNode base = objectMapper.valueToTree(mapper.aEntrada(entidad));
        I entrada;
        try {
            entrada = objectMapper.treeToValue(MergePatch.aplicar(base, parche), claseEntrada);
        } catch (JacksonException e) {
            throw DatosInvalidosException.desdeJson(e);
        }
        validar(entrada);
        validarReglasPropias(entrada, actual);
        referencias.verificar(entrada, claseEntidad);
        mapper.aplicar(entrada, entidad);
        verificarUnoAUno(entidad);
    }

    /**
     * {@inheritDoc}
     * Rechaza la eliminación si el registro todavía tiene registros asociados
     * en algún campo marcado con {@link BloqueaEliminacion}. Por ejemplo, una
     * universidad con estudiantes no se borra hasta reasignarlos o eliminarlos.
     * También revisa las partes que se eliminarían en cascada (composiciones),
     * porque borrarlas podría dejar registros huérfanos.
     * Antes de borrar, quita las referencias a la entidad que guardan sus
     * relacionadas (ver {@link #desvincular(Object)}).
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(ID id) {
        E entidad = buscar(id);
        String asociados = describirAsociados(entidad);
        if (asociados != null) {
            throw new EntidadEnUsoException("No se puede eliminar porque tiene registros asociados: "
                    + asociados + ". Reasígnalos o elimínalos primero.");
        }
        desvincular(entidad);
        try {
            baseRepository.delete(entidad);
            baseRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // Red de seguridad: una relación sin @BloqueaEliminacion que la base rechaza.
            throw new EntidadEnUsoException("No se puede eliminar porque otros registros lo usan.");
        }
    }

    /**
     * Verifica las reglas de validación del DTO de entrada.
     *
     * <p>Se valida acá y no con {@code @Valid} en el controlador porque una
     * edición recibe solo algunos campos: las reglas se comprueban sobre la
     * entrada ya combinada con los valores que tenía el registro.</p>
     *
     * @param entrada datos a punto de guardarse
     * @throws ValidacionException con el mensaje de cada campo inválido
     */
    private void validar(I entrada) {
        Set<ConstraintViolation<I>> violaciones = validator.validate(entrada);
        if (violaciones.isEmpty()) {
            return;
        }
        Map<String, String> errores = new TreeMap<>();
        for (ConstraintViolation<I> violacion : violaciones) {
            errores.merge(violacion.getPropertyPath().toString(), violacion.getMessage(), (a, b) -> a + "; " + b);
        }
        throw new ValidacionException(errores);
    }

    /**
     * Punto de extensión para reglas que las anotaciones de validación no
     * pueden expresar, como que un nombre no se repita. Se ejecuta después de
     * las validaciones de las anotaciones y antes de tocar la entidad; por
     * defecto no hace nada.
     *
     * @param entrada datos recibidos, ya combinados con los actuales en un PATCH
     * @param actual  registro que se modifica, o {@code null} en un alta
     * @throws ValidacionException      si una regla de un campo no se cumple
     * @throws DatosInvalidosException  si el pedido no es válido por otro motivo
     */
    protected void validarReglasPropias(I entrada, E actual) {
    }

    /**
     * Verifica que cada relación uno a uno apunte a un registro libre.
     *
     * <p>En una relación uno a uno, por ejemplo proyecto → solución, cada
     * solución puede pertenecer a un solo proyecto (la columna es
     * {@code UNIQUE}). Si el registro elegido ya pertenece a otro, se
     * responde con un error en ese campo en lugar del error de la base.</p>
     *
     * @param entidad registro a punto de guardarse, con sus relaciones resueltas
     */
    @SuppressWarnings("unchecked") // la clase de la entidad es E
    private void verificarUnoAUno(E entidad) {
        Map<String, String> errores = new TreeMap<>();
        Class<?> claseEntidad = Hibernate.getClass(entidad);
        String nombreEntidad = entityManager.getMetamodel().entity(claseEntidad).getName();
        for (Class<?> clase = claseEntidad; clase != null; clase = clase.getSuperclass()) {
            for (Field campo : clase.getDeclaredFields()) {
                if (!campo.isAnnotationPresent(OneToOne.class) || !campo.getAnnotation(OneToOne.class).mappedBy().isEmpty()) {
                    continue;
                }
                campo.setAccessible(true);
                Object elegido = leer(campo, entidad);
                if (elegido == null) {
                    continue;
                }
                String consulta = "select e from " + nombreEntidad + " e where e." + campo.getName() + " = :elegido"
                        + (entidad.getId() != null ? " and e.id <> :id" : "");
                TypedQuery<E> query = entityManager.createQuery(consulta, (Class<E>) claseEntidad)
                        .setParameter("elegido", elegido)
                        // En una edición, no enviar a la base los cambios pendientes: provocarían
                        // el mismo error de la restricción UNIQUE que se quiere evitar.
                        .setFlushMode(FlushModeType.COMMIT)
                        .setMaxResults(1);
                if (entidad.getId() != null) {
                    query.setParameter("id", entidad.getId());
                }
                query.getResultStream().findFirst().ifPresent(otro ->
                        errores.put(campo.getName(), "ya pertenece a '" + otro.getEtiqueta() + "'"));
            }
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    /**
     * Describe los registros asociados que impiden eliminar la entidad.
     *
     * @param entidad registro que se quiere eliminar
     * @return un texto como {@code "2 estudiantes y 1 docente"}, o
     *         {@code null} si no tiene registros asociados
     */
    private String describirAsociados(E entidad) {
        List<String> partes = listarAsociados(entidad, "");
        if (partes.isEmpty()) {
            return null;
        }
        if (partes.size() == 1) {
            return partes.get(0);
        }
        return String.join(", ", partes.subList(0, partes.size() - 1)) + " y " + partes.get(partes.size() - 1);
    }

    /**
     * Cuenta los registros asociados en los campos marcados con
     * {@link BloqueaEliminacion} y repite la revisión en las partes que se
     * eliminan con la entidad ({@link Composicion}).
     *
     * @param entidad registro a revisar
     * @param sufijo  texto que indica de qué parte vienen, por ejemplo
     *                {@code " en su ejecución del proyecto"}
     */
    private List<String> listarAsociados(Object entidad, String sufijo) {
        Object objeto = Hibernate.unproxy(entidad);
        List<String> partes = new ArrayList<>();
        for (Class<?> clase = objeto.getClass(); clase != null; clase = clase.getSuperclass()) {
            for (Field campo : clase.getDeclaredFields()) {
                BloqueaEliminacion regla = campo.getAnnotation(BloqueaEliminacion.class);
                Composicion composicion = campo.getAnnotation(Composicion.class);
                if (regla == null && composicion == null) {
                    continue;
                }
                campo.setAccessible(true);
                Collection<?> registros = comoColeccion(leer(campo, objeto));
                if (regla != null && !registros.isEmpty()) {
                    int cantidad = registros.size();
                    String nombre = cantidad == 1 || regla.plural().isEmpty() ? regla.singular() : regla.plural();
                    partes.add(cantidad + " " + nombre + sufijo);
                }
                if (composicion != null) {
                    for (Object parte : registros) {
                        partes.addAll(listarAsociados(parte, " en su " + composicion.value()));
                    }
                }
            }
        }
        return partes;
    }

    /**
     * Quita las referencias a la entidad que guardan sus relacionadas en el
     * lado inverso de una relación bidireccional (el campo con {@code mappedBy}).
     *
     * <p>JPA pide mantener los dos lados de una relación bidireccional. Por
     * ejemplo, al borrar un proyecto, su solución sigue cargada en memoria y
     * su campo {@code proyectoDeGrado} apunta al proyecto borrado: desde
     * Hibernate 6.6, eso hace fallar el borrado.</p>
     *
     * <p>Se tienen en cuenta la entidad y las partes de sus {@link Composicion}
     * (que se borran con ella). Solo se tocan las referencias que guardan los
     * registros que <em>no</em> se borran: las de las partes hacia su todo se
     * conservan, porque el borrado en cascada las sigue. Las colecciones que
     * todavía no se cargaron se dejan como están: no guardan referencias en
     * memoria y cargarlas solo agregaría consultas.</p>
     *
     * @param entidad registro que se va a eliminar
     */
    private void desvincular(Object entidad) {
        Set<Object> aBorrar = Collections.newSetFromMap(new IdentityHashMap<>());
        reunirConSusPartes(Hibernate.unproxy(entidad), aBorrar);
        for (Object objeto : aBorrar) {
            for (Class<?> clase = objeto.getClass(); clase != null; clase = clase.getSuperclass()) {
                for (Field campo : clase.getDeclaredFields()) {
                    if (!esLadoDuenio(campo)) {
                        continue;
                    }
                    campo.setAccessible(true);
                    for (Object relacionada : comoColeccion(leer(campo, objeto))) {
                        if (!Hibernate.isInitialized(relacionada)) {
                            continue;
                        }
                        Object real = Hibernate.unproxy(relacionada);
                        Field inverso = ladoInverso(real.getClass(), campo);
                        if (inverso == null || aBorrar.contains(real)) {
                            continue;
                        }
                        Object referencia = leer(inverso, real);
                        if (referencia instanceof Collection<?> lista) {
                            if (Hibernate.isInitialized(lista)) {
                                lista.removeIf(elemento -> Hibernate.unproxy(elemento) == objeto);
                            }
                        } else if (referencia != null && Hibernate.unproxy(referencia) == objeto) {
                            escribir(inverso, real, null);
                        }
                    }
                }
            }
        }
    }

    /** Agrega a {@code destino} el objeto y, recursivamente, las partes de sus {@link Composicion}. */
    private void reunirConSusPartes(Object objeto, Set<Object> destino) {
        if (!destino.add(objeto)) {
            return;
        }
        for (Class<?> clase = objeto.getClass(); clase != null; clase = clase.getSuperclass()) {
            for (Field campo : clase.getDeclaredFields()) {
                if (campo.isAnnotationPresent(Composicion.class)) {
                    campo.setAccessible(true);
                    for (Object parte : comoColeccion(leer(campo, objeto))) {
                        reunirConSusPartes(Hibernate.unproxy(parte), destino);
                    }
                }
            }
        }
    }

    /** Indica si el campo es el lado dueño de una relación (el que tiene la clave foránea). */
    private static boolean esLadoDuenio(Field campo) {
        return campo.isAnnotationPresent(ManyToOne.class)
                || (campo.isAnnotationPresent(OneToOne.class) && campo.getAnnotation(OneToOne.class).mappedBy().isEmpty())
                || (campo.isAnnotationPresent(ManyToMany.class) && campo.getAnnotation(ManyToMany.class).mappedBy().isEmpty());
    }

    /**
     * Busca en una clase el lado inverso de una relación: el campo cuyo
     * {@code mappedBy} nombra al campo dueño <em>y</em> cuyo tipo es la clase
     * que declara ese campo.
     *
     * <p>Comparar solo el nombre no alcanza: {@code Soluciones} tiene dos
     * lados inversos con {@code mappedBy = "soluciones"}, uno que viene de
     * {@code ProyectoDeGrado} y otro de {@code Estudiante}.</p>
     *
     * @return el campo, accesible, o {@code null} si la relación es unidireccional
     */
    private static Field ladoInverso(Class<?> clase, Field duenio) {
        for (Class<?> actual = clase; actual != null; actual = actual.getSuperclass()) {
            for (Field campo : actual.getDeclaredFields()) {
                String mappedBy = campo.isAnnotationPresent(OneToOne.class) ? campo.getAnnotation(OneToOne.class).mappedBy()
                        : campo.isAnnotationPresent(OneToMany.class) ? campo.getAnnotation(OneToMany.class).mappedBy()
                        : campo.isAnnotationPresent(ManyToMany.class) ? campo.getAnnotation(ManyToMany.class).mappedBy()
                        : "";
                if (mappedBy.equals(duenio.getName())
                        && tipoRelacionado(campo).isAssignableFrom(duenio.getDeclaringClass())) {
                    campo.setAccessible(true);
                    return campo;
                }
            }
        }
        return null;
    }

    /** Devuelve la clase del otro extremo de una relación: el tipo del campo o el de los elementos de la colección. */
    private static Class<?> tipoRelacionado(Field campo) {
        if (Collection.class.isAssignableFrom(campo.getType())
                && campo.getGenericType() instanceof ParameterizedType generico
                && generico.getActualTypeArguments()[0] instanceof Class<?> elemento) {
            return elemento;
        }
        return campo.getType();
    }

    /** Trata un valor de relación como colección: una lista tal cual, un registro como lista de uno. */
    private static Collection<?> comoColeccion(Object valor) {
        if (valor instanceof Collection<?> lista) {
            return lista;
        }
        return valor == null ? List.of() : List.of(valor);
    }

    /** Lee un campo por reflexión; los campos de las entidades siempre son accesibles. */
    private static Object leer(Field campo, Object objeto) {
        try {
            return campo.get(objeto);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("No se pudo leer el campo " + campo.getName(), e);
        }
    }

    /** Escribe un campo por reflexión. */
    private static void escribir(Field campo, Object objeto, Object valor) {
        try {
            campo.set(objeto, valor);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("No se pudo escribir el campo " + campo.getName(), e);
        }
    }
}
