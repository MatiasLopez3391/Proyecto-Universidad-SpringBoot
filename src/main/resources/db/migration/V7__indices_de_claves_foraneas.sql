-- Índices para las claves foráneas que no tenían ninguno.
--
-- PostgreSQL indexa solo las claves primarias y las columnas UNIQUE; una clave
-- foránea queda sin índice salvo que se cree a mano. Sin él:
-- - buscar los registros de un "padre" (por ejemplo, las recolecciones de una
--   universidad) recorre la tabla entera;
-- - borrar o cambiar el id de un padre obliga a PostgreSQL a recorrer la tabla
--   hija entera para verificar que nadie lo referencie.
--
-- En las tablas intermedias la clave primaria (a, b) ya sirve para buscar por
-- "a"; falta el índice para buscar por "b".
--
-- Una consulta que lo verifica (no devuelve filas cuando todas están cubiertas):
--   SELECT c.conrelid::regclass, a.attname
--   FROM pg_constraint c
--   JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = c.conkey[1]
--   WHERE c.contype = 'f'
--     AND NOT EXISTS (SELECT 1 FROM pg_index i
--                     WHERE i.indrelid = c.conrelid AND i.indkey[0] = c.conkey[1]);

CREATE INDEX idx_recoleccion_universidad         ON recoleccion_de_informacion (universidad_id);
CREATE INDEX idx_personal_docente_recopilacion   ON personal_docente (recopilacion_id);
CREATE INDEX idx_problema_interfaz_interfaz      ON problema_interfaz (interfaz_id);
CREATE INDEX idx_necesidad_interfaz_interfaz     ON necesidad_interfaz (interfaz_id);
CREATE INDEX idx_docente_universidad_universidad ON docente_universidad (universidad_id);
CREATE INDEX idx_universidad_region_region       ON universidad_region (region_id);
CREATE INDEX idx_estudiante_solucion_solucion    ON estudiante_solucion (solucion_id);
