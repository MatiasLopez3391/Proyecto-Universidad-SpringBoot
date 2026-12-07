-- Datos de ejemplo para desarrollo y demostraciones.
-- Se cargan solo si spring.flyway.locations incluye classpath:db/datos-ejemplo
-- (lo hace por defecto; ver application.properties).

-- 1. UNIVERSIDAD
INSERT INTO universidad (id, cuna_del_conocimiento, diferentes_carreras, privada, publica) VALUES
                                                                                               (1, 'ITU Mendoza', 'Ingeniería en Sistemas, Administración, Diseño', 'No', 'Sí'),
                                                                                               (2, 'UNCuyo', 'Medicina, Derecho, Ingeniería, Ciencias Exactas', 'No', 'Sí'),
                                                                                               (3, 'UMAZA', 'Nutrición, Kinesiología, Farmacia', 'Sí', 'No');

-- 2. REGION
INSERT INTO region (id, aspectos_socio_culturales, nivel_grupal, nivel_personal, parte_especifica_del_pais) VALUES
                                                                                                                (1, 'Cultura vitivinicola y turismo de montana', 'Comunidad universitaria activa', 'Interes en tecnologia', 'Mendoza'),
                                                                                                                (2, 'Polo agroindustrial y educativo', 'Cooperativas estudiantiles', 'Vocacion de servicio', 'San Juan'),
                                                                                                                (3, 'Zona rural con acceso limitado a educacion superior', 'Grupos comunitarios organizados', 'Necesidad de formacion tecnica', 'San Rafael');

-- 3. SOLUCIONES
INSERT INTO soluciones (id, alternativas) VALUES
                                              (1, 'Plataforma web de gestion academica con modulo de seguimiento de proyectos'),
                                              (2, 'App movil para conectar estudiantes con mentores y recursos bibliograficos'),
                                              (3, 'Sistema de alertas tempranas para detectar abandono universitario');

-- 4. PROYECTO_DE_GRADO
INSERT INTO proyecto_de_grado (id, titulo, objetivo, alcance, costo, tiempo_de_realizacion, viabilidad, plan_de_proyecto, soluciones_id) VALUES
                                                                                                                                             (1, 'Sistema de Gestion Academica ITU', 'Digitalizar los procesos administrativos', 'Modulos de inscripcion, notas y asistencia', 15000, 12, 8, 'Fase 1: analisis. Fase 2: desarrollo. Fase 3: pruebas.', 1),
                                                                                                                                             (2, 'App de Tutoria Virtual', 'Reducir el abandono estudiantil', 'Estudiantes de primer año de todas las carreras', 8000, 8, 9, 'Prototipo en mes 2, beta en mes 5, lanzamiento en mes 8.', 2),
                                                                                                                                             (3, 'Sistema de Alertas Academicas', 'Detectar estudiantes en riesgo de abandono', 'Carreras de ingenieria de ITU', 5000, 6, 7, 'Analisis de datos historicos, modelo predictivo, dashboard.', 3);

-- 5. PERSONAL_DOCENTE
INSERT INTO personal_docente (id, nombre, apellido, conocimiento, experiencia, trayectoria, universidad_id) VALUES
                                                                                                                (1, 'Carlos', 'Fernandez', 'Programacion Orientada a Objetos, Java, Spring Boot', 'Docente e investigador en sistemas distribuidos', 15, 1),
                                                                                                                (2, 'Laura', 'Gomez', 'Base de datos, SQL, Data Mining', 'Consultora en inteligencia de negocios', 10, 1),
                                                                                                                (3, 'Martin', 'Rodriguez', 'Redes, Seguridad Informatica, Linux', 'Administrador de sistemas en empresa privada', 8, 2),
                                                                                                                (4, 'Ana', 'Martinez', 'Desarrollo web, React, Node.js', 'Full-stack developer y docente universitaria', 6, 1);

-- 6. EJECUCION_DEL_PROYECTO
INSERT INTO ejecucion_del_proyecto (id, proyecto_de_grado_terminado, recursos_disponibles, proyecto_de_grado_id) VALUES
                                                                                                                     (1, 'En curso', 3, 1),
                                                                                                                     (2, 'En curso', 2, 2),
                                                                                                                     (3, 'Finalizado', 1, 3);

-- 7. EJECUCION_DOCENTE
INSERT INTO ejecucion_docente (ejecucion_id, docente_id) VALUES
                                                             (1, 1), (1, 2), (2, 4), (3, 2), (3, 3);

-- 8. ESTUDIANTE
INSERT INTO estudiante (id, nombre, apellido, aspiranteagrado, universidad_id, docente_id, proyecto_id, ejecucion_id) VALUES
                                                                                                                          (1, 'Matias', 'Lopez', 1, 1, 1, 1, 1),
                                                                                                                          (2, 'Valentina', 'Perez', 1, 1, 1, 1, 1),
                                                                                                                          (3, 'Santiago', 'Torres', 1, 1, 2, 2, 2),
                                                                                                                          (4, 'Lucia', 'Ramirez', 0, 2, 3, 2, 2),
                                                                                                                          (5, 'Tomas', 'Diaz', 1, 1, 4, 3, 3),
                                                                                                                          (6, 'Camila', 'Suarez', 1, 1, 4, 3, 3);

-- 9. PROBLEMAS
INSERT INTO problemas (id, definir, region_id) VALUES
                                                   (1, 'Alto indice de abandono estudiantil en primer año de carreras tecnicas', 1),
                                                   (2, 'Falta de digitalizacion en los procesos administrativos universitarios', 1),
                                                   (3, 'Escaso acceso a recursos bibliograficos actualizados en zonas alejadas', 3);

-- 10. RECOLECCION_DE_INFORMACION
INSERT INTO recoleccion_de_informacion (id, datos_de_los_afectados, datos_de_los_directamente_interesados) VALUES
                                                                                                               (1, 'Encuestas a 200 estudiantes de primer año sobre dificultades academicas', 'Entrevistas a 15 docentes sobre causas de abandono'),
                                                                                                               (2, 'Relevamiento de procesos administrativos en 3 facultades', 'Consultas al personal no docente y bedeles'),
                                                                                                               (3, 'Formularios enviados a comunidades rurales sobre acceso educativo', 'Datos de ONGs educativas de la region');

-- 11. RECOPILACION
INSERT INTO recopilacion (id, datos_mayor_favorabilidad, datos_mayor_urgencia, recoleccion_id) VALUES
                                                                                                   (1, 'Tutorias personalizadas reducen abandono en un 40%', 'Intervencion en los primeros 60 dias del cursado', 1),
                                                                                                   (2, 'Automatizacion de inscripciones reduce errores en un 70%', 'Sistema de notas digitalizado para el proximo ciclo lectivo', 2),
                                                                                                   (3, 'Biblioteca digital aumenta rendimiento academico', 'Acceso a internet estable como requisito previo', 3);

-- 12. INTERFAZ_INGRESO_INFORMACION
INSERT INTO interfaz_ingreso_informacion (id, comentarios_abiertos_en_linea, formulario_en_linea, plataforma_de_software, recoleccion_id) VALUES
                                                                                                                                              (1, 'Foro abierto en campus virtual', 'Google Forms con 15 preguntas estructuradas', 'Moodle + Google Workspace', 1),
                                                                                                                                              (2, 'Canal de Slack para sugerencias del personal', 'Formulario interno del sistema administrativo', 'Sistema de gestion propio + Slack', 2),
                                                                                                                                              (3, 'Grupo de WhatsApp comunitario', 'Formulario offline impreso y luego digitalizado', 'WhatsApp + Excel', 3);

-- 13. NECESIDADES
INSERT INTO necesidades (id, definir, region_id, problema_id, recoleccion_id) VALUES
                                                                                  (1, 'Sistema de seguimiento personalizado del progreso academico estudiantil', 1, 1, 1),
                                                                                  (2, 'Portal web unificado para tramites y gestion de materias', 1, 2, 2),
                                                                                  (3, 'Plataforma de acceso a libros y papers cientificos gratuitos', 3, 3, 3),
                                                                                  (4, 'Programa de mentorias entre estudiantes avanzados y de primer año', 1, 1, 1);

-- 14. RESULTADOS
INSERT INTO resultados (id, implementacion_finalizada, efectos_positivosynegativos, medidas_de_satisfaccion_de_diferentes_aspectos, soluciones_id, ejecucion_id) VALUES
                                                                                                                                                                     (1, 'Parcial - modulos de inscripcion y notas completados', 7, 8, 1, 1),
                                                                                                                                                                     (2, 'Parcial - version beta disponible para 50 usuarios', 8, 9, 2, 2),
                                                                                                                                                                     (3, 'Completa - sistema en produccion desde marzo 2025', 9, 9, 3, 3);

-- Los próximos registros empiezan en el id 10, para no chocar con los de ejemplo.
ALTER TABLE universidad ALTER COLUMN id RESTART WITH 10;
ALTER TABLE personal_docente ALTER COLUMN id RESTART WITH 10;
ALTER TABLE proyecto_de_grado ALTER COLUMN id RESTART WITH 10;
ALTER TABLE ejecucion_del_proyecto ALTER COLUMN id RESTART WITH 10;
ALTER TABLE estudiante ALTER COLUMN id RESTART WITH 10;
ALTER TABLE region ALTER COLUMN id RESTART WITH 10;
ALTER TABLE problemas ALTER COLUMN id RESTART WITH 10;
ALTER TABLE necesidades ALTER COLUMN id RESTART WITH 10;
ALTER TABLE recoleccion_de_informacion ALTER COLUMN id RESTART WITH 10;
ALTER TABLE recopilacion ALTER COLUMN id RESTART WITH 10;
ALTER TABLE interfaz_ingreso_informacion ALTER COLUMN id RESTART WITH 10;
ALTER TABLE soluciones ALTER COLUMN id RESTART WITH 10;
ALTER TABLE resultados ALTER COLUMN id RESTART WITH 10;