import axios from 'axios';
import { auth } from '../firebase';

const BASE_URL = '/api/v1';

// Evento que avisa que el backend rechazó la sesión (SesionContext lo escucha y la cierra).
export const SESION_RECHAZADA = 'sesion-rechazada';

// Cada pedido lleva el ID token de Firebase. getIdToken() lo renueva solo cuando
// está por vencer (duran una hora); el resto de las veces devuelve el guardado.
axios.interceptors.request.use(async (pedido) => {
  const usuario = auth?.currentUser;
  if (usuario) pedido.headers.Authorization = `Bearer ${await usuario.getIdToken()}`;
  return pedido;
});

// Si el backend responde 401 con una sesión abierta, el token pudo vencer entre que se
// leyó y se usó: se fuerza uno nuevo y se reintenta una sola vez. Si vuelve a fallar,
// la sesión no sirve y se avisa para cerrarla.
axios.interceptors.response.use(
  (respuesta) => respuesta,
  async (error) => {
    const pedido = error.config;
    const usuario = auth?.currentUser;
    if (error.response?.status === 401 && usuario && pedido) {
      if (!pedido.reintentado) {
        pedido.reintentado = true;
        await usuario.getIdToken(true);
        return axios(pedido);
      }
      window.dispatchEvent(new Event(SESION_RECHAZADA));
    }
    return Promise.reject(error);
  }
);

// Quién inició sesión y si es administrador: {correo, nombre, administrador}.
export const sesionService = {
  obtener: () => axios.get(`${BASE_URL}/sesion`),
};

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
