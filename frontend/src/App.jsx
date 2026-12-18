import { useState } from 'react';
import { Ban, CircleCheck, LogOut, Pause, Play } from 'lucide-react';
import GenericCRUD from './components/GenericCRUD';
import Landing from './components/Landing';
import Login from './components/Login';
import { useSesion } from './auth/SesionContext';
import {
  universidadService, estudianteService, personalDocenteService,
  proyectoDeGradoService, ejecucionService, regionService,
  problemasService, necesidadesService, solucionesService,
  resultadosService, recoleccionService, recopilacionService, interfazService,
  carreraService, conocimientoService
} from './services/api';

const SECTIONS = [
  {
    group: 'Entidades Principales',
    items: [
      {
        key: 'universidad', label: 'Universidades', icon: '🏛️', service: universidadService,
        bg: 'https://images.unsplash.com/photo-1592280771190-3e2e4d571952?w=1200&q=80',
        fields: [
          { name: 'cunaDelConocimiento', label: 'Cuna del Conocimiento' },
          { name: 'carreras',            label: 'Carreras', relacion: carreraService, multiple: true },
          { name: 'esPublica',           label: 'Pública', type: 'boolean' },
          { name: 'regiones',            label: 'Regiones', relacion: regionService, multiple: true },
        ]
      },
      {
        key: 'estudiante', label: 'Estudiantes', icon: '📖', service: estudianteService,
        bg: 'https://picsum.photos/seed/estudiantes/1200/400',
        fields: [
          { name: 'nombre',          label: 'Nombre' },
          { name: 'apellido',        label: 'Apellido' },
          { name: 'aspiranteAGrado', label: 'Aspirante a Grado', type: 'boolean' },
          { name: 'universidad', label: 'Universidad', relacion: universidadService },
          { name: 'docente', label: 'Docente', relacion: personalDocenteService },
          { name: 'proyectoDeGrado', label: 'Proyecto de Grado', relacion: proyectoDeGradoService },
          // La ejecución es la de su proyecto: se muestra, pero no se elige.
          { name: 'ejecucion', label: 'Ejecución', relacion: ejecucionService, soloLectura: true },
          { name: 'soluciones', label: 'Soluciones', relacion: solucionesService, multiple: true },
        ]
      },
      {
        key: 'docente', label: 'Personal Docente', icon: '🎓', service: personalDocenteService,
        bg: 'https://images.unsplash.com/photo-1544531585-9847b68c8c86?w=1200&q=80',
        fields: [
          { name: 'nombre',       label: 'Nombre' },
          { name: 'apellido',     label: 'Apellido' },
          { name: 'conocimientos', label: 'Conocimientos', relacion: conocimientoService, multiple: true },
          { name: 'experiencia',  label: 'Experiencia' },
          { name: 'trayectoria',  label: 'Trayectoria (años)', type: 'number' },
          { name: 'universidades', label: 'Universidades', relacion: universidadService, multiple: true },
          { name: 'recopilacion', label: 'Recopilación', relacion: recopilacionService },
        ]
      },
      {
        key: 'proyecto', label: 'Proyectos de Grado', icon: '📜', service: proyectoDeGradoService,
        bg: 'https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=1200&q=80',
        fields: [
          { name: 'titulo',             label: 'Título' },
          { name: 'objetivo',           label: 'Objetivo' },
          { name: 'alcance',            label: 'Alcance' },
          { name: 'costo',              label: 'Costo', type: 'number' },
          { name: 'tiempoDeRealizacion',label: 'Tiempo (meses)', type: 'number' },
          { name: 'planDeProyecto',     label: 'Plan de Proyecto' },
          { name: 'viabilidad',         label: 'Viabilidad (1-10)', type: 'number' },
          { name: 'soluciones', label: 'Soluciones', relacion: solucionesService, unico: true },
        ]
      },
      {
        key: 'ejecucion', label: 'Ejecuciones', icon: '⚙️', service: ejecucionService,
        // El estado cambia solo con estas acciones; cada fila muestra las que su estado permite.
        acciones: [
          { clave: 'COMENZAR',  texto: 'Comenzar',  icono: Play },
          { clave: 'PAUSAR',    texto: 'Pausar',    icono: Pause },
          { clave: 'REANUDAR',  texto: 'Reanudar',  icono: Play },
          { clave: 'FINALIZAR', texto: 'Finalizar', icono: CircleCheck,
            confirmar: '¿Finalizar la ejecución? Después no se puede reanudar.' },
          { clave: 'CANCELAR',  texto: 'Cancelar',  icono: Ban, peligro: true,
            confirmar: '¿Cancelar la ejecución? No se puede deshacer.' },
        ],
        bg: 'https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=1200&q=80',
        fields: [
          { name: 'estado', label: 'Estado', soloLectura: true, opciones: [
            { valor: 'PENDIENTE',  texto: 'Pendiente' },
            { valor: 'EN_CURSO',   texto: 'En curso' },
            { valor: 'PAUSADO',    texto: 'Pausado' },
            { valor: 'FINALIZADO', texto: 'Finalizado' },
            { valor: 'CANCELADO',  texto: 'Cancelado' },
          ] },
          { name: 'recursosDisponibles',      label: 'Recursos Disponibles', type: 'number' },
          { name: 'proyectoDeGrado', label: 'Proyecto de Grado', relacion: proyectoDeGradoService, unico: true },
          { name: 'docentes', label: 'Docentes', relacion: personalDocenteService, multiple: true },
        ]
      },
    ]
  },
  {
    group: 'Contexto Social',
    items: [
      {
        key: 'region', label: 'Regiones', icon: '🗺️', service: regionService,
        bg: 'https://images.unsplash.com/photo-1524661135-423995f22d0b?w=1200&q=80',
        fields: [
          { name: 'aspectosSocioCulturales', label: 'Aspectos Socioculturales' },
          { name: 'nivelGrupal',             label: 'Nivel Grupal' },
          { name: 'nivelPersonal',           label: 'Nivel Personal' },
          { name: 'parteEspecificaDelPais',  label: 'Parte del País' },
        ]
      },
      {
        key: 'problemas', label: 'Problemas', icon: '⚡', service: problemasService,
        bg: 'https://images.unsplash.com/photo-1486312338219-ce68d2c6f44d?w=1200&q=80',
        fields: [
          { name: 'definir', label: 'Definición del Problema' },
          { name: 'region', label: 'Región', relacion: regionService },
          { name: 'interfaces', label: 'Interfaces de Ingreso', relacion: interfazService, multiple: true },
        ]
      },
      {
        key: 'necesidades', label: 'Necesidades', icon: '🔍', service: necesidadesService,
        bg: 'https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=1200&q=80',
        fields: [
          { name: 'definir', label: 'Definición de la Necesidad' },
          { name: 'region', label: 'Región', relacion: regionService },
          { name: 'interfaces', label: 'Interfaces de Ingreso', relacion: interfazService, multiple: true },
        ]
      },
    ]
  },
  {
    group: 'Información y Resultados',
    items: [
      {
        key: 'recoleccion', label: 'Recolección', icon: '📊', service: recoleccionService,
        bg: 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=1200&q=80',
        fields: [
          { name: 'datosDeLosAfectados',               label: 'Datos de Afectados' },
          { name: 'datosDeLosDirectamenteInteresados', label: 'Datos de Interesados' },
          { name: 'universidad', label: 'Universidad', relacion: universidadService },
        ]
      },
      {
        key: 'recopilacion', label: 'Recopilación', icon: '🗂️', service: recopilacionService,
        bg: 'https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?w=1200&q=80',
        fields: [
          { name: 'datosMayorFavorabilidad', label: 'Mayor Favorabilidad' },
          { name: 'datosMayorUrgencia',      label: 'Mayor Urgencia' },
          { name: 'recoleccion', label: 'Recolección', relacion: recoleccionService, unico: true },
        ]
      },
      {
        key: 'interfaz', label: 'Interfaz de Ingreso', icon: '💻', service: interfazService,
        bg: 'https://images.unsplash.com/photo-1499951360447-b19be8fe80f5?w=1200&q=80',
        fields: [
          { name: 'comentariosAbiertosEnLinea', label: 'Comentarios en Línea' },
          { name: 'formularioEnLinea',          label: 'Formulario en Línea' },
          { name: 'plataformaDeSoftware',       label: 'Plataforma de Software' },
          { name: 'recoleccion', label: 'Recolección', relacion: recoleccionService, unico: true },
        ]
      },
      {
        key: 'soluciones', label: 'Soluciones', icon: '💡', service: solucionesService,
        bg: 'https://images.unsplash.com/photo-1532012197267-da84d127e765?w=1200&q=80',
        fields: [
          { name: 'alternativas', label: 'Alternativas' },
        ]
      },
      {
        key: 'resultados', label: 'Resultados', icon: '📈', service: resultadosService,
        bg: 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=1200&q=80',
        fields: [
          { name: 'implementacionFinalizada',                   label: 'Implementación Finalizada' },
          { name: 'efectosPositivosYNegativos',                 label: 'Efectos (+/-)', type: 'number' },
          { name: 'medidasDeSatisfaccionDeDiferentesAspectos',  label: 'Satisfacción', type: 'number' },
          { name: 'ejecucion', label: 'Ejecución', relacion: ejecucionService, unico: true },
        ]
      },
    ]
  },
  {
    // Catálogos compartidos: cada nombre se carga una vez y lo eligen varias universidades o docentes.
    group: 'Catálogos',
    items: [
      {
        key: 'carreras', label: 'Carreras', icon: '🎒', service: carreraService,
        bg: 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=1200&q=80',
        fields: [
          { name: 'nombre', label: 'Nombre' },
        ]
      },
      {
        key: 'conocimientos', label: 'Conocimientos', icon: '🧠', service: conocimientoService,
        bg: 'https://images.unsplash.com/photo-1555993539-1732b0258235?w=1200&q=80',
        fields: [
          { name: 'nombre', label: 'Nombre' },
        ]
      },
    ]
  }
];

const CSS = `
  @import url('https://fonts.googleapis.com/css2?family=Cormorant+Garamond:ital,wght@0,300;0,400;0,600;1,300;1,400&family=Jost:wght@300;400;500;600&display=swap');

  *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

  :root {
    --sky: #e8f4fd;
    --sky2: #d0eaf8;
    --sky3: #b8dff3;
    --ice: #f0f8ff;
    --white: #ffffff;
    --diamond: #f7fbff;
    --accent: #4a90d9;
    --accent2: #2c6fad;
    --accent3: #6baed6;
    --text: #1a3a5c;
    --text2: #4a6880;
    --text3: #7a9ab0;
    --border: rgba(74,144,217,0.18);
    --shadow: 0 4px 24px rgba(44,111,173,0.10);
    --shadow2: 0 8px 40px rgba(44,111,173,0.16);
    --radius: 16px;
    --radius2: 10px;
    --font-display: 'Cormorant Garamond', Georgia, serif;
    --font-body: 'Jost', 'Segoe UI', sans-serif;
  }

  body {
    font-family: var(--font-body);
    background: var(--ice);
    color: var(--text);
    min-height: 100vh;
  }

  .app-shell { display: flex; min-height: 100vh; }

  /* === SIDEBAR === */
  .sidebar {
    width: 260px;
    min-height: 100vh;
    background: linear-gradient(180deg, #1a3a5c 0%, #1d4e7a 60%, #2c6fad 100%);
    display: flex;
    flex-direction: column;
    flex-shrink: 0;
    position: sticky;
    top: 0;
    height: 100vh;
    overflow-y: auto;
  }
  .sidebar-logo {
    padding: 28px 22px 20px;
    border-bottom: 1px solid rgba(255,255,255,0.10);
  }
  .sidebar-logo-title {
    font-family: var(--font-display);
    font-size: 22px;
    font-weight: 600;
    color: #e8f4fd;
    letter-spacing: 0.5px;
    line-height: 1.2;
  }
  .sidebar-logo-sub {
    font-size: 11px;
    color: rgba(232,244,253,0.55);
    letter-spacing: 2px;
    text-transform: uppercase;
    margin-top: 4px;
  }
  .sidebar-group-label {
    padding: 18px 22px 6px;
    font-size: 10px;
    font-weight: 600;
    letter-spacing: 2.5px;
    text-transform: uppercase;
    color: rgba(232,244,253,0.40);
  }
  .sidebar-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 22px;
    cursor: pointer;
    font-size: 13.5px;
    font-weight: 400;
    color: rgba(232,244,253,0.75);
    border-left: 3px solid transparent;
    transition: all 0.18s ease;
    user-select: none;
  }
  .sidebar-item:hover {
    color: #e8f4fd;
    background: rgba(255,255,255,0.07);
    border-left-color: rgba(107,174,214,0.5);
  }
  .sidebar-item.active {
    color: #e8f4fd;
    background: rgba(255,255,255,0.12);
    border-left-color: #6baed6;
    font-weight: 500;
  }
  .sidebar-item-icon { font-size: 15px; width: 20px; text-align: center; }
  /* Pie de la barra lateral: siempre visible, aunque la lista de secciones no entre. */
  .sidebar-pie {
    margin-top: auto;
    position: sticky; bottom: 0;
    background: #24619b;
    box-shadow: 0 -6px 16px rgba(26,58,92,0.25);
  }
  /* Usuario con sesión. */
  .sidebar-usuario {
    display: flex; align-items: center; gap: 10px;
    padding: 14px 16px 14px 22px;
    border-top: 1px solid rgba(255,255,255,0.08);
  }
  .sidebar-usuario-foto {
    width: 32px; height: 32px; border-radius: 50%; flex-shrink: 0;
    display: inline-flex; align-items: center; justify-content: center;
    background: rgba(255,255,255,0.15); color: #e8f4fd; font-weight: 600; text-transform: uppercase;
  }
  .sidebar-usuario-datos { min-width: 0; flex: 1; }
  .sidebar-usuario-nombre {
    font-size: 13px; color: #e8f4fd;
    white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
  }
  .sidebar-usuario-rol { font-size: 10.5px; letter-spacing: 1px; text-transform: uppercase; color: rgba(232,244,253,0.45); }
  .sidebar-salir {
    width: 30px; height: 30px; border-radius: 8px; flex-shrink: 0;
    display: inline-flex; align-items: center; justify-content: center;
    background: transparent; border: 1px solid rgba(255,255,255,0.15); color: rgba(232,244,253,0.75); cursor: pointer;
  }
  .sidebar-salir:hover { background: rgba(255,255,255,0.10); color: #e8f4fd; }
  .sidebar-salir:focus-visible { outline: 2px solid #6baed6; outline-offset: 2px; }
  .sidebar-footer {
    padding: 16px 22px;
    border-top: 1px solid rgba(255,255,255,0.08);
    font-size: 10.5px;
    color: rgba(232,244,253,0.28);
    letter-spacing: 0.5px;
  }

  /* === MAIN CONTENT === */
  .main-content { flex: 1; overflow-y: auto; }

  /* === HEADER BANNER === */
  .section-banner {
    height: 180px;
    background-size: cover;
    background-position: center;
    position: relative;
    display: flex;
    align-items: flex-end;
    padding: 0 32px 24px;
    flex-shrink: 0;
  }
  .section-banner::after {
    content: '';
    position: absolute;
    inset: 0;
    background: linear-gradient(to bottom, rgba(26,58,92,0.30) 0%, rgba(26,58,92,0.72) 100%);
  }
  .section-banner-content { position: relative; z-index: 1; }
  .section-banner-title {
    font-family: var(--font-display);
    font-size: 32px;
    font-weight: 300;
    color: #fff;
    letter-spacing: 1px;
    line-height: 1;
  }
  .section-banner-sub {
    font-size: 12px;
    color: rgba(255,255,255,0.65);
    letter-spacing: 2px;
    text-transform: uppercase;
    margin-top: 4px;
  }

  /* === CRUD CONTAINER === */
  .crud-container { padding: 28px 32px; }

  /* === TOP BAR === */
  .crud-topbar {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 20px;
  }

  /* === BUTTONS === */
  .btn {
    padding: 8px 18px;
    border-radius: 8px;
    border: none;
    cursor: pointer;
    font-family: var(--font-body);
    font-size: 13px;
    font-weight: 500;
    letter-spacing: 0.3px;
    transition: all 0.16s ease;
    display: inline-flex;
    align-items: center;
    gap: 6px;
  }
  .btn-primary {
    background: var(--accent2);
    color: #fff;
    box-shadow: 0 2px 10px rgba(44,111,173,0.25);
  }
  .btn-primary:hover { background: #235d94; box-shadow: 0 4px 16px rgba(44,111,173,0.35); transform: translateY(-1px); }
  /* Botones de las filas: solo un ícono, con un título flotante (data-tooltip). */
  .acciones-fila { display: flex; gap: 6px; flex-wrap: nowrap; }
  .btn-icono {
    position: relative;
    width: 32px; height: 32px;
    display: inline-flex; align-items: center; justify-content: center;
    border-radius: 8px;
    border: 1px solid var(--sky3);
    background: var(--sky2);
    color: var(--accent2);
    cursor: pointer;
    transition: background 0.15s, border-color 0.15s;
  }
  .btn-icono:hover { background: var(--sky3); border-color: var(--accent3); }
  .btn-icono:focus-visible { outline: 2px solid var(--accent2); outline-offset: 2px; }
  .btn-icono-peligro { color: #a04060; background: rgba(160,64,96,0.06); border-color: rgba(160,64,96,0.18); }
  .btn-icono-peligro:hover { background: rgba(160,64,96,0.12); border-color: rgba(160,64,96,0.35); }
  .btn-icono::after {
    content: attr(data-tooltip);
    position: absolute;
    bottom: calc(100% + 6px); left: 50%;
    transform: translate(-50%, 3px);
    padding: 4px 8px;
    border-radius: 6px;
    background: #1a3a5c;
    color: #fff;
    font-size: 12px; font-weight: 500; letter-spacing: 0; text-transform: none;
    white-space: nowrap;
    pointer-events: none;
    opacity: 0;
    transition: opacity 0.12s, transform 0.12s;
    z-index: 20;
  }
  .btn-icono:hover::after, .btn-icono:focus-visible::after { opacity: 1; transform: translate(-50%, 0); }
  .btn-cancel {
    background: var(--sky);
    color: var(--text2);
    border: 1px solid var(--border);
  }
  .btn-cancel:hover { background: var(--sky2); }

  /* === TABLE === */
  .table-wrap {
    background: var(--white);
    border-radius: var(--radius);
    box-shadow: var(--shadow);
    overflow: hidden;
    border: 1px solid var(--border);
  }
  table { width: 100%; border-collapse: collapse; }
  thead tr { background: linear-gradient(90deg, #1a3a5c, #2c6fad); }
  th {
    padding: 13px 18px;
    text-align: left;
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 1.5px;
    text-transform: uppercase;
    color: rgba(232,244,253,0.90);
  }
  td { padding: 12px 18px; font-size: 13.5px; color: var(--text); border-bottom: 1px solid var(--sky); }
  tbody tr:last-child td { border-bottom: none; }
  tbody tr:hover td { background: var(--diamond); }

  /* === ID BADGE === */
  .id-badge {
    display: inline-block;
    padding: 2px 9px;
    border-radius: 20px;
    background: var(--sky2);
    color: var(--accent2);
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 0.5px;
  }

  /* === PAGINACIÓN === */
  .paginacion {
    display: flex; align-items: center; justify-content: center; gap: 16px;
    margin-top: 16px; font-size: 13px; color: var(--text3);
  }
  .btn-pagina { background: var(--white); color: var(--accent2); border: 1px solid var(--border); }
  .btn-pagina:hover:not(:disabled) { background: var(--sky3); }
  .btn-pagina:disabled { opacity: 0.45; cursor: default; }

  /* === EMPTY STATE === */
  .empty-state {
    text-align: center;
    padding: 48px;
    color: var(--text3);
    font-size: 14px;
    font-style: italic;
  }

  /* === ERROR BANNER === */
  .error-banner {
    padding: 12px 18px;
    background: rgba(160,64,96,0.07);
    border: 1px solid rgba(160,64,96,0.20);
    border-radius: var(--radius2);
    color: #8c2040;
    font-size: 13px;
    margin-bottom: 18px;
  }

  /* === LOADING === */
  .loading { text-align: center; padding: 48px; color: var(--text3); font-size: 14px; }

  /* === MODAL === */
  .modal-overlay {
    position: fixed; inset: 0; z-index: 1000;
    background: rgba(26,58,92,0.35);
    backdrop-filter: blur(4px);
    display: flex; align-items: center; justify-content: center;
  }
  .modal-box {
    background: var(--white);
    border-radius: var(--radius);
    padding: 32px 36px;
    width: 480px;
    max-height: 85vh;
    overflow-y: auto;
    box-shadow: var(--shadow2);
    border: 1px solid var(--border);
    animation: modalIn 0.22s ease;
  }
  @keyframes modalIn {
    from { opacity:0; transform:translateY(12px) scale(0.98); }
    to   { opacity:1; transform:translateY(0) scale(1); }
  }
  .modal-title {
    font-family: var(--font-display);
    font-size: 24px;
    font-weight: 400;
    color: var(--text);
    margin-bottom: 22px;
    padding-bottom: 14px;
    border-bottom: 1px solid var(--border);
  }
  .form-group { margin-bottom: 16px; }
  .form-label {
    display: block;
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 1px;
    text-transform: uppercase;
    color: var(--text2);
    margin-bottom: 6px;
  }
  .form-input {
    width: 100%;
    padding: 10px 14px;
    border-radius: var(--radius2);
    border: 1px solid var(--sky3);
    background: var(--diamond);
    font-family: var(--font-body);
    font-size: 14px;
    color: var(--text);
    outline: none;
    transition: border-color 0.15s ease, box-shadow 0.15s ease;
  }
  select.form-input[multiple] { min-height: 110px; padding: 6px 8px; }
  .form-hint { font-size: 11px; color: var(--text3); margin-top: 4px; }
  .form-check { display: flex; align-items: center; gap: 8px; font-size: 14px; color: var(--text); cursor: pointer; }
  .form-check input { width: 18px; height: 18px; accent-color: var(--accent); cursor: pointer; }
  .error-banner ul { margin: 6px 0 0; padding-left: 18px; }
  .form-input:focus {
    border-color: var(--accent);
    box-shadow: 0 0 0 3px rgba(74,144,217,0.12);
    background: var(--white);
  }
  .modal-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 24px;
    padding-top: 18px;
    border-top: 1px solid var(--border);
  }
`;

export default function App() {
  const [screen, setScreen] = useState('landing'); // 'landing' | 'app'
  const [active, setActive] = useState(SECTIONS[0].items[0].key);
  const { usuario, sesion, cerrarSesion } = useSesion();

  const allItems = SECTIONS.flatMap(s => s.items);
  const current = allItems.find(i => i.key === active);

  // Sin sesión solo se ve la pantalla de inicio. Si la sesión se cierra o vence
  // mientras se usa el sistema, se vuelve a ella.
  if (screen === 'landing' || !usuario || !sesion) {
    return (
        <>
          <style>{CSS}</style>
          <Landing>
            <Login onEnter={() => setScreen('app')} />
          </Landing>
        </>
    );
  }

  const salir = async () => {
    await cerrarSesion();
    setScreen('landing');
  };

  return (
      <>
        <style>{CSS}</style>
        <div className="app-shell">
          <aside className="sidebar">
            <div className="sidebar-logo">
              <div className="sidebar-logo-title">Sistema Universidad</div>
              <div className="sidebar-logo-sub">Gestión Académica</div>
            </div>
            {SECTIONS.map(section => (
                <div key={section.group}>
                  <div className="sidebar-group-label">{section.group}</div>
                  {section.items.map(item => (
                      <div
                          key={item.key}
                          className={`sidebar-item ${active === item.key ? 'active' : ''}`}
                          onClick={() => setActive(item.key)}
                      >
                        <span className="sidebar-item-icon">{item.icon}</span>
                        {item.label}
                      </div>
                  ))}
                </div>
            ))}
            <div className="sidebar-pie">
              <div className="sidebar-usuario">
                {usuario.photoURL
                    ? <img className="sidebar-usuario-foto" src={usuario.photoURL} alt="" referrerPolicy="no-referrer" />
                    : <span className="sidebar-usuario-foto" aria-hidden="true">{(sesion.nombre ?? sesion.correo).charAt(0)}</span>}
                <div className="sidebar-usuario-datos">
                  <div className="sidebar-usuario-nombre" title={sesion.correo}>{sesion.nombre ?? sesion.correo}</div>
                  <div className="sidebar-usuario-rol">{sesion.administrador ? 'Administrador' : 'Solo lectura'}</div>
                </div>
                <button className="sidebar-salir" onClick={salir} aria-label="Cerrar sesión" title="Cerrar sesión">
                  <LogOut size={16} />
                </button>
              </div>
              <div className="sidebar-footer">Spring Boot · PostgreSQL · React</div>
            </div>
          </aside>

          <main className="main-content">
            {current && (
                <>
                  <div
                      className="section-banner"
                      style={{ backgroundImage: `url(${current.bg})` }}
                  >
                    <div className="section-banner-content">
                      <div className="section-banner-title">{current.icon} {current.label}</div>
                      <div className="section-banner-sub">Gestión de registros</div>
                    </div>
                  </div>
                  <GenericCRUD
                      key={current.key}
                      title={current.label}
                      service={current.service}
                      fields={current.fields}
                      acciones={current.acciones}
                      puedeEditar={sesion.administrador}
                  />
                </>
            )}
          </main>
        </div>
      </>
  );
}