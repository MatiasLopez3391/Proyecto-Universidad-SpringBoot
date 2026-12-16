-- Datos de ejemplo para las relaciones nuevas de V5.
-- Va en datos-ejemplo, como V2: solo se aplica donde se cargan los datos de ejemplo.

-- Cada recolección la hace la universidad de la región que releva.
UPDATE recoleccion_de_informacion SET universidad_id = 1 WHERE id = 1;  -- ITU Mendoza: abandono en primer año
UPDATE recoleccion_de_informacion SET universidad_id = 2 WHERE id = 2;  -- UNCuyo: procesos administrativos
UPDATE recoleccion_de_informacion SET universidad_id = 3 WHERE id = 3;  -- UMAZA: comunidades rurales

-- Regiones con las que interactúa cada universidad.
INSERT INTO universidad_region (universidad_id, region_id) VALUES
    (1, 1),
    (2, 1), (2, 2),
    (3, 3);

-- Docentes que participan en cada recopilación.
UPDATE personal_docente SET recopilacion_id = 1 WHERE id IN (1, 2);
UPDATE personal_docente SET recopilacion_id = 2 WHERE id = 3;
UPDATE personal_docente SET recopilacion_id = 3 WHERE id = 4;

-- Cada estudiante piensa la solución de su proyecto de grado.
INSERT INTO estudiante_solucion (estudiante_id, solucion_id)
SELECT e.id, p.soluciones_id
FROM estudiante e
JOIN proyecto_de_grado p ON p.id = e.proyecto_id
WHERE p.soluciones_id IS NOT NULL;
