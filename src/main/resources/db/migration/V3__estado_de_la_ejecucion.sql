-- El estado de la ejecución pasa de texto libre a un valor fijo
-- (enum EstadoEjecucion en el código).

UPDATE ejecucion_del_proyecto
SET proyecto_de_grado_terminado = CASE lower(trim(proyecto_de_grado_terminado))
    WHEN 'pendiente'  THEN 'PENDIENTE'
    WHEN 'en curso'   THEN 'EN_CURSO'
    WHEN 'pausado'    THEN 'PAUSADO'
    WHEN 'finalizado' THEN 'FINALIZADO'
    WHEN 'terminado'  THEN 'FINALIZADO'
    WHEN 'cancelado'  THEN 'CANCELADO'
    ELSE 'PENDIENTE'
END;

ALTER TABLE ejecucion_del_proyecto
    ALTER COLUMN proyecto_de_grado_terminado SET NOT NULL,
    ALTER COLUMN proyecto_de_grado_terminado SET DEFAULT 'PENDIENTE',
    ADD CONSTRAINT chk_ejecucion_estado CHECK (proyecto_de_grado_terminado IN
        ('PENDIENTE', 'EN_CURSO', 'PAUSADO', 'FINALIZADO', 'CANCELADO'));
