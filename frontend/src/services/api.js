import axios from 'axios';

const BASE_URL = '/api/v1';

// Función genérica para crear un servicio CRUD para cada entidad
const createService = (endpoint) => ({
  getAll:    ()         => axios.get(`${BASE_URL}/${endpoint}`),
  // Una página de la lista, ordenada por id: {content, page: {number, size, totalElements, totalPages}}.
  getPage:   (page, size) => axios.get(`${BASE_URL}/${endpoint}/page`, { params: { page, size, sort: 'id' } }),
  getById:   (id)       => axios.get(`${BASE_URL}/${endpoint}/${id}`),
  create:    (data)     => axios.post(`${BASE_URL}/${endpoint}`, data),
  // Edición parcial (RFC 7396): solo los campos enviados cambian; null borra el valor.
  update:    (id, data) => axios.patch(`${BASE_URL}/${endpoint}/${id}`, data,
                                       { headers: { 'Content-Type': 'application/merge-patch+json' } }),
  remove:    (id)       => axios.delete(`${BASE_URL}/${endpoint}/${id}`),
  // Acción sobre un registro, por ejemplo POST /ejecuciones/1/comenzar.
  accion:    (id, nombre) => axios.post(`${BASE_URL}/${endpoint}/${id}/${nombre}`),
});

export const universidadService        = createService('universidades');
export const estudianteService         = createService('estudiantes');
export const personalDocenteService    = createService('personal-docente');
export const proyectoDeGradoService    = createService('proyectos-de-grado');
export const ejecucionService          = createService('ejecuciones');
export const regionService             = createService('regiones');
export const problemasService          = createService('problemas');
export const necesidadesService        = createService('necesidades');
export const solucionesService         = createService('soluciones');
export const resultadosService         = createService('resultados');
export const recoleccionService        = createService('recolecciones');
export const recopilacionService       = createService('recopilaciones');
export const interfazService           = createService('interfaces-ingreso');
export const carreraService            = createService('carreras');
export const conocimientoService       = createService('conocimientos');
