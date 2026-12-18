import { useState, useEffect } from 'react';
import { Pencil, Trash2 } from 'lucide-react';

// Botón de una fila: un ícono con un título flotante que dice qué hace (data-tooltip, ver
// .btn-icono en App.jsx). aria-label da el mismo texto a los lectores de pantalla.
function BotonIcono({ titulo, icono: Icono, peligro = false, onClick }) {
  return (
      <button
          type="button"
          className={peligro ? 'btn-icono btn-icono-peligro' : 'btn-icono'}
          aria-label={titulo}
          data-tooltip={titulo}
          onClick={onClick}
      >
        <Icono size={16} strokeWidth={2} aria-hidden="true" />
      </button>
  );
}


// Devuelve solo los campos de "actual" que difieren de "antes" (comparando su JSON).
const soloLoQueCambio = (actual, antes) => Object.fromEntries(
  Object.entries(actual).filter(([campo, valor]) => JSON.stringify(valor) !== JSON.stringify(antes[campo])));

// Filas por página de la tabla.
const TAMANIO_DE_PAGINA = 20;

// puedeEditar: muestra los botones para crear, editar, borrar y aplicar acciones. Es solo
// comodidad para quien no es administrador: el backend rechaza esos pedidos igual (403).
export default function GenericCRUD({ title, service, fields, acciones = [], puedeEditar = false }) {
  const [items, setItems]     = useState([]);
  const [pagina, setPagina]   = useState({ number: 0, totalPages: 0, totalElements: 0 });
  const [todos, setTodos]     = useState([]);   // todos los registros, para las relaciones uno a uno
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState(null);
  const [showForm, setShowForm]   = useState(false);
  const [editing, setEditing]     = useState(null);
  const [formData, setFormData]   = useState({});
  const [inicial, setInicial]     = useState({});   // valores al abrir la edición
  const [opciones, setOpciones]   = useState({});
  const [errorForm, setErrorForm] = useState(null);   // error al guardar, se muestra dentro del formulario

  // Campos que apuntan a otra entidad (se eligen con un desplegable).
  const relaciones = fields.filter(f => f.relacion);
  // Las relaciones de solo lectura se muestran en la tabla, pero no se cargan ni se envían.
  const relacionesEditables = relaciones.filter(f => !f.soloLectura);
  // Campos que se muestran en la tabla pero no se editan en el formulario (por ejemplo,
  // el estado de una ejecución, que solo cambia con acciones).
  const editables = fields.filter(f => !f.soloLectura);

  const initForm = () => {
    const init = {};
    editables.forEach(f => init[f.name] = f.multiple ? [] : f.type === 'boolean' ? false : '');
    return init;
  };

  // Carga una página de la tabla (por defecto, la actual). Si quedó vacía, por ejemplo
  // al borrar el único registro de la última página, vuelve a la anterior.
  const load = async (numero = pagina.number) => {
    setLoading(true); setError(null);
    try {
      const res = await service.getPage(numero, TAMANIO_DE_PAGINA);
      if (res.data.content.length === 0 && numero > 0) return load(numero - 1);
      setItems(res.data.content);
      setPagina(res.data.page);
    } catch {
      setError('No se pudieron cargar los datos del servidor.');
    } finally {
      setLoading(false);
    }
  };

  // Carga las opciones de cada desplegable: lista de {id, etiqueta}.
  const cargarOpciones = async () => {
    const resultado = {};
    await Promise.all(relacionesEditables.map(async f => {
      try {
        const res = await f.relacion.getAll();
        resultado[f.name] = res.data.map(r => ({ id: r.id, etiqueta: r.etiqueta }));
      } catch { resultado[f.name] = []; }
    }));
    setOpciones(resultado);
  };

  useEffect(() => { load(0); cargarOpciones(); }, []);

  // Las relaciones uno a uno necesitan saber qué opción ya usa otro registro, aunque esté
  // en otra página: al abrir el formulario se piden todos los registros.
  const hayUnicos = fields.some(f => f.unico);
  const cargarTodos = async () => {
    if (!hayUnicos) return;
    try { setTodos((await service.getAll()).data); } catch { setTodos([]); }
  };

  // En una relación uno a uno (campo con "unico"), cada opción puede pertenecer a un solo
  // registro. Devuelve el otro registro que ya la tiene, o undefined si está libre.
  // El backend hace el mismo control; esto solo evita elegir una opción que va a fallar.
  const ocupadaPor = (f, id) => f.unico
    ? todos.find(item => item.id !== editing?.id && item[f.name]?.id === id)
    : undefined;

  // Valor de una celda: las relaciones llegan como {id, etiqueta}.
  const mostrar = (f, valor) => {
    if (valor === null || valor === undefined) return '—';
    if (f.multiple) return valor.length ? valor.map(v => v.etiqueta).join(', ') : '—';
    if (f.relacion) return valor.etiqueta;
    if (f.opciones) return f.opciones.find(o => o.valor === valor)?.texto ?? String(valor);
    if (f.type === 'boolean') return valor ? 'Sí' : 'No';
    return String(valor);
  };

  // Arma el mensaje a partir de la respuesta de error (RFC 9457).
  // Si hay errores de validación, muestra cada campo con su etiqueta del formulario.
  const mensajeDeError = (e, porDefecto) => {
    const datos = e.response?.data;
    if (datos?.errores) {
      const etiqueta = nombre => fields.find(f => f.name === nombre)?.label ?? nombre;
      return (
        <>
          {datos.detail}
          <ul>
            {Object.entries(datos.errores).map(([campo, mensaje]) =>
              <li key={campo}><strong>{etiqueta(campo)}</strong>: {mensaje}</li>)}
          </ul>
        </>
      );
    }
    return datos?.detail ?? porDefecto;
  };

  // Arma el JSON a enviar: cada relación viaja como {id} o null.
  const armarPayload = (datos = formData) => {
    const payload = { ...datos };
    // Un desplegable sin elegir viaja como null, para que el backend responda "es obligatorio".
    fields.filter(f => f.opciones).forEach(f => { if (payload[f.name] === '') payload[f.name] = null; });
    relacionesEditables.forEach(f => {
      const valor = datos[f.name];
      payload[f.name] = f.multiple
        ? valor.map(id => ({ id: Number(id) }))
        : (valor ? { id: Number(valor) } : null);
    });
    return payload;
  };

  const openCreate = () => {
    setEditing(null); setFormData(initForm()); setErrorForm(null); cargarTodos(); setShowForm(true);
  };
  const openEdit   = (item) => {
    cargarTodos();
    setEditing(item);
    const data = {};
    editables.forEach(f => {
      const valor = item[f.name];
      if (f.multiple)      data[f.name] = (valor ?? []).map(v => String(v.id));
      else if (f.relacion) data[f.name] = valor ? String(valor.id) : '';
      else                 data[f.name] = valor ?? '';
    });
    setFormData(data);
    setInicial(data);
    setErrorForm(null);
    setShowForm(true);
  };
  // Acciones de un registro (por ejemplo, comenzar o finalizar una ejecución). El backend
  // informa en "accionesDisponibles" cuáles se pueden aplicar, y solo esas se muestran.
  const handleAccion = async (item, accion) => {
    if (accion.confirmar && !window.confirm(accion.confirmar)) return;
    try { await service.accion(item.id, accion.clave.toLowerCase()); load(); }
    catch (e) { setError(mensajeDeError(e, 'No se pudo aplicar la acción.')); }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('¿Confirmar eliminación de este registro?')) return;
    try { await service.remove(id); load(); }
    catch (e) { setError(mensajeDeError(e, 'Error al eliminar el registro.')); }
  };
  const handleSubmit = async () => {
    try {
      if (editing) {
        // PATCH: solo viajan los campos que el usuario cambió.
        const cambios = soloLoQueCambio(armarPayload(), armarPayload(inicial));
        if (Object.keys(cambios).length > 0) await service.update(editing.id, cambios);
        setShowForm(false); load();
      } else {
        // Un registro nuevo tiene el id más alto: queda en la última página.
        await service.create(armarPayload());
        setShowForm(false); load(Math.floor(pagina.totalElements / TAMANIO_DE_PAGINA));
      }
    } catch (e) { setErrorForm(mensajeDeError(e, 'Error al guardar. Verificá los datos ingresados.')); }
  };

  // En la tabla: hasta 3 campos de texto y hasta 3 relaciones.
  const displayFields = [
    ...fields.filter(f => !f.relacion).slice(0, 3),
    ...relaciones.slice(0, 3),
  ];

  return (
      <div className="crud-container">
        {error && <div className="error-banner">{error}</div>}

        {puedeEditar && (
            <div className="crud-topbar">
              <button className="btn btn-primary" onClick={openCreate}>
                + Nuevo registro
              </button>
            </div>
        )}

        {loading ? (
            <div className="loading">Cargando datos…</div>
        ) : (
            <>
            <div className="table-wrap">
              <table>
                <thead>
                <tr>
                  <th>ID</th>
                  {displayFields.map(f => <th key={f.name}>{f.label}</th>)}
                  {puedeEditar && <th>Acciones</th>}
                </tr>
                </thead>
                <tbody>
                {items.length === 0 ? (
                    <tr><td colSpan={displayFields.length + (puedeEditar ? 2 : 1)} style={{ padding: 0 }}>
                      <div className="empty-state">Sin registros disponibles</div>
                    </td></tr>
                ) : items.map(item => (
                    <tr key={item.id}>
                      <td><span className="id-badge">{item.id}</span></td>
                      {displayFields.map(f => (
                          <td key={f.name}>{mostrar(f, item[f.name])}</td>
                      ))}
                      {puedeEditar && <td>
                        <div className="acciones-fila">
                          {acciones.filter(a => item.accionesDisponibles?.includes(a.clave)).map(a => (
                              <BotonIcono key={a.clave} titulo={a.texto} icono={a.icono} peligro={a.peligro}
                                          onClick={() => handleAccion(item, a)} />
                          ))}
                          <BotonIcono titulo="Editar" icono={Pencil} onClick={() => openEdit(item)} />
                          <BotonIcono titulo="Eliminar" icono={Trash2} peligro onClick={() => handleDelete(item.id)} />
                        </div>
                      </td>}
                    </tr>
                ))}
                </tbody>
              </table>
            </div>
              {pagina.totalPages > 1 && (
                  <div className="paginacion">
                    <button className="btn btn-pagina" disabled={pagina.number === 0}
                            onClick={() => load(pagina.number - 1)}>← Anterior</button>
                    <span>Página {pagina.number + 1} de {pagina.totalPages} · {pagina.totalElements} registros</span>
                    <button className="btn btn-pagina" disabled={pagina.number + 1 >= pagina.totalPages}
                            onClick={() => load(pagina.number + 1)}>Siguiente →</button>
                  </div>
              )}
            </>
        )}

        {showForm && (
            <div className="modal-overlay" onClick={() => setShowForm(false)}>
              <div className="modal-box" onClick={e => e.stopPropagation()}>
                <div className="modal-title">
                  {editing ? `Editar ${title}` : `Nuevo registro — ${title}`}
                </div>
                {editables.map(f => (
                    <div key={f.name} className="form-group">
                      <label className="form-label">{f.label}</label>
                      {f.multiple ? (
                          <>
                            <select
                                className="form-input"
                                multiple
                                value={formData[f.name] ?? []}
                                onChange={e => setFormData({...formData,
                                  [f.name]: Array.from(e.target.selectedOptions, o => o.value)})}
                            >
                              {(opciones[f.name] ?? []).map(o => <option key={o.id} value={o.id}>{o.etiqueta}</option>)}
                            </select>
                            <div className="form-hint">Ctrl + clic para elegir varios.</div>
                          </>
                      ) : f.opciones ? (
                          <select
                              className="form-input"
                              value={formData[f.name] ?? ''}
                              onChange={e => setFormData({...formData, [f.name]: e.target.value})}
                          >
                            <option value="">— Elegir —</option>
                            {f.opciones.map(o => <option key={o.valor} value={o.valor}>{o.texto}</option>)}
                          </select>
                      ) : f.relacion ? (
                          <select
                              className="form-input"
                              value={formData[f.name] ?? ''}
                              onChange={e => setFormData({...formData, [f.name]: e.target.value})}
                          >
                            <option value="">— Sin asignar —</option>
                            {(opciones[f.name] ?? []).map(o => {
                              const duenio = ocupadaPor(f, o.id);
                              return (
                                <option key={o.id} value={o.id} disabled={!!duenio}>
                                  {duenio ? `${o.etiqueta} (ya pertenece a: ${duenio.etiqueta})` : o.etiqueta}
                                </option>
                              );
                            })}
                          </select>
                      ) : f.type === 'boolean' ? (
                          <label className="form-check">
                            <input
                                type="checkbox"
                                checked={!!formData[f.name]}
                                onChange={e => setFormData({...formData, [f.name]: e.target.checked})}
                            />
                            Sí
                          </label>
                      ) : (
                          <input
                              className="form-input"
                              type={f.type || 'text'}
                              value={formData[f.name] ?? ''}
                              onChange={e => setFormData({...formData, [f.name]: e.target.value})}
                              placeholder={f.label}
                          />
                      )}
                    </div>
                ))}
                {errorForm && <div className="error-banner">{errorForm}</div>}
                <div className="modal-actions">
                  <button className="btn btn-cancel" onClick={() => setShowForm(false)}>Cancelar</button>
                  <button className="btn btn-primary" onClick={handleSubmit}>
                    {editing ? 'Actualizar' : 'Guardar'}
                  </button>
                </div>
              </div>
            </div>
        )}
      </div>
  );
}