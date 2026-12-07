import { useState, useEffect } from 'react';

export default function GenericCRUD({ title, service, fields }) {
  const [items, setItems]     = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState(null);
  const [showForm, setShowForm]   = useState(false);
  const [editing, setEditing]     = useState(null);
  const [formData, setFormData]   = useState({});

  const initForm = () => {
    const init = {};
    fields.forEach(f => init[f.name] = '');
    return init;
  };

  const load = async () => {
    setLoading(true); setError(null);
    try {
      const res = await service.getAll();
      setItems(Array.isArray(res.data) ? res.data : res.data.content ?? []);
    } catch {
      setError('No se pudieron cargar los datos del servidor.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const openCreate = () => { setEditing(null); setFormData(initForm()); setShowForm(true); };
  const openEdit   = (item) => {
    setEditing(item);
    const data = {};
    fields.forEach(f => data[f.name] = item[f.name] ?? '');
    setFormData(data);
    setShowForm(true);
  };
  const handleDelete = async (id) => {
    if (!window.confirm('¿Confirmar eliminación de este registro?')) return;
    try { await service.remove(id); load(); }
    catch (e) { setError(e.response?.data?.error ?? 'Error al eliminar el registro.'); }
  };
  const handleSubmit = async () => {
    try {
      if (editing) await service.update(editing.id, formData);
      else         await service.create(formData);
      setShowForm(false); load();
    } catch { setError('Error al guardar. Verificá los datos ingresados.'); }
  };

  const displayFields = fields.slice(0, 4);

  return (
      <div className="crud-container">
        {error && <div className="error-banner">{error}</div>}

        <div className="crud-topbar">
          <button className="btn btn-primary" onClick={openCreate}>
            + Nuevo registro
          </button>
        </div>

        {loading ? (
            <div className="loading">Cargando datos…</div>
        ) : (
            <div className="table-wrap">
              <table>
                <thead>
                <tr>
                  <th>ID</th>
                  {displayFields.map(f => <th key={f.name}>{f.label}</th>)}
                  <th>Acciones</th>
                </tr>
                </thead>
                <tbody>
                {items.length === 0 ? (
                    <tr><td colSpan={displayFields.length + 2} style={{ padding: 0 }}>
                      <div className="empty-state">Sin registros disponibles</div>
                    </td></tr>
                ) : items.map(item => (
                    <tr key={item.id}>
                      <td><span className="id-badge">{item.id}</span></td>
                      {displayFields.map(f => (
                          <td key={f.name}>{item[f.name] !== null && item[f.name] !== undefined ? String(item[f.name]) : '—'}</td>
                      ))}
                      <td>
                        <button className="btn btn-edit" onClick={() => openEdit(item)}>Editar</button>
                        <button className="btn btn-delete" onClick={() => handleDelete(item.id)}>Eliminar</button>
                      </td>
                    </tr>
                ))}
                </tbody>
              </table>
            </div>
        )}

        {showForm && (
            <div className="modal-overlay" onClick={() => setShowForm(false)}>
              <div className="modal-box" onClick={e => e.stopPropagation()}>
                <div className="modal-title">
                  {editing ? `Editar ${title}` : `Nuevo registro — ${title}`}
                </div>
                {fields.map(f => (
                    <div key={f.name} className="form-group">
                      <label className="form-label">{f.label}</label>
                      <input
                          className="form-input"
                          type={f.type || 'text'}
                          value={formData[f.name] ?? ''}
                          onChange={e => setFormData({...formData, [f.name]: e.target.value})}
                          placeholder={f.label}
                      />
                    </div>
                ))}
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